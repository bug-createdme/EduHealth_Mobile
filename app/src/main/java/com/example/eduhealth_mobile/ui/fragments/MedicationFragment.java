package com.example.eduhealth_mobile.ui.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentMedicationBinding;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.models.MedicalSent;
import com.example.eduhealth_mobile.ui.adapters.MedicalSentAdapter;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;
import com.example.eduhealth_mobile.viewmodel.MedicalSentViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for Medication Delivery Requests
 */
public class MedicationFragment extends Fragment {
    private FragmentMedicationBinding binding;
    private MedicalSentViewModel medicalSentViewModel;
    private GuardianDashboardViewModel guardianViewModel;
    private MedicalSentAdapter adapter;
    private List<MedicalSent> medicalSents = new ArrayList<>();
    private List<MedicalRecord> students = new ArrayList<>();
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMedicationBinding.inflate(inflater, container, false);
        setupImagePicker();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModels();
        setupRecyclerView();
        setupSwipeRefresh();
        setupFab();
        observeData();
        loadData();
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                }
            }
        );
    }

    private void setupViewModels() {
        medicalSentViewModel = new ViewModelProvider(this).get(MedicalSentViewModel.class);
        guardianViewModel = new ViewModelProvider(this).get(GuardianDashboardViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new MedicalSentAdapter(medicalSents, new MedicalSentAdapter.OnMedicationActionListener() {
            @Override
            public void onEdit(MedicalSent medicalSent) {
                showEditMedicationDialog(medicalSent);
            }

            @Override
            public void onDelete(MedicalSent medicalSent) {
                confirmDeleteMedication(medicalSent);
            }
        });
        
        binding.recyclerViewMedication.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewMedication.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshMedication.setOnRefreshListener(this::loadData);
    }

    private void setupFab() {
        binding.fabAddMedication.setOnClickListener(v -> showAddMedicationDialog());
    }

    private void observeData() {
        // Observe medication requests
        medicalSentViewModel.getMedicalSents().observe(getViewLifecycleOwner(), medications -> {
            binding.swipeRefreshMedication.setRefreshing(false);
            
            if (medications != null && !medications.isEmpty()) {
                medicalSents.clear();
                medicalSents.addAll(medications);
                adapter.notifyDataSetChanged();
                
                binding.recyclerViewMedication.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            } else {
                binding.recyclerViewMedication.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });

        // Observe students for dropdown
        guardianViewModel.getMedicalRecords().observe(getViewLifecycleOwner(), records -> {
            if (records != null) {
                students.clear();
                students.addAll(records);
            }
        });

        medicalSentViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            binding.swipeRefreshMedication.setRefreshing(false);
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadData() {
        binding.swipeRefreshMedication.setRefreshing(true);
        medicalSentViewModel.loadMedicalSents();
        guardianViewModel.getMedicalRecords();
    }

    private void showAddMedicationDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_medication, null);
        
        TextView tvTitle = dialogView.findViewById(R.id.tvTitle);
        AutoCompleteTextView studentSpinner = dialogView.findViewById(R.id.studentSpinner);
        TextInputEditText medicineNameEditText = dialogView.findViewById(R.id.medicineNameEditText);
        TextInputEditText noteEditText = dialogView.findViewById(R.id.noteEditText);
        MaterialButton btnSelectImage = dialogView.findViewById(R.id.btnSelectImage);
        TextView tvImageName = dialogView.findViewById(R.id.tvImageName);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);

        tvTitle.setText("Thêm yêu cầu gửi thuốc");
        selectedImageUri = null;

        // Setup student dropdown
        List<String> studentNames = new ArrayList<>();
        for (MedicalRecord record : students) {
            studentNames.add(record.getFullname());
        }
        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(
            requireContext(), android.R.layout.simple_dropdown_item_1line, studentNames);
        studentSpinner.setAdapter(studentAdapter);

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String studentName = studentSpinner.getText().toString().trim();
            String medicineName = medicineNameEditText.getText() != null ? 
                medicineNameEditText.getText().toString().trim() : "";
            String note = noteEditText.getText() != null ? 
                noteEditText.getText().toString().trim() : "";

            if (studentName.isEmpty() || medicineName.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
                return;
            }

            // Find student ID
            int studentId = -1;
            for (MedicalRecord record : students) {
                if (record.getFullname().equals(studentName)) {
                    studentId = record.getUserId();
                    break;
                }
            }

            if (studentId == -1) {
                Toast.makeText(requireContext(), "Không tìm thấy học sinh", Toast.LENGTH_SHORT).show();
                return;
            }

            createMedication(studentId, medicineName, note);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showEditMedicationDialog(MedicalSent medicalSent) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_medication, null);
        
        TextView tvTitle = dialogView.findViewById(R.id.tvTitle);
        AutoCompleteTextView studentSpinner = dialogView.findViewById(R.id.studentSpinner);
        TextInputEditText medicineNameEditText = dialogView.findViewById(R.id.medicineNameEditText);
        TextInputEditText noteEditText = dialogView.findViewById(R.id.noteEditText);
        MaterialButton btnSelectImage = dialogView.findViewById(R.id.btnSelectImage);
        TextView tvImageName = dialogView.findViewById(R.id.tvImageName);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancel);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);

        tvTitle.setText("Sửa yêu cầu gửi thuốc");
        selectedImageUri = null;

        // Setup student dropdown
        List<String> studentNames = new ArrayList<>();
        for (MedicalRecord record : students) {
            studentNames.add(record.getFullname());
        }
        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(
            requireContext(), android.R.layout.simple_dropdown_item_1line, studentNames);
        studentSpinner.setAdapter(studentAdapter);

        // Fill existing data
        studentSpinner.setText(medicalSent.getStudentName(), false);
        medicineNameEditText.setText(medicalSent.getMedicineName());
        noteEditText.setText(medicalSent.getNote());
        btnSave.setText("Cập nhật");

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String studentName = studentSpinner.getText().toString().trim();
            String medicineName = medicineNameEditText.getText() != null ? 
                medicineNameEditText.getText().toString().trim() : "";
            String note = noteEditText.getText() != null ? 
                noteEditText.getText().toString().trim() : "";

            if (studentName.isEmpty() || medicineName.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
                return;
            }

            // Find student ID
            int studentId = -1;
            for (MedicalRecord record : students) {
                if (record.getFullname().equals(studentName)) {
                    studentId = record.getUserId();
                    break;
                }
            }

            if (studentId == -1) {
                Toast.makeText(requireContext(), "Không tìm thấy học sinh", Toast.LENGTH_SHORT).show();
                return;
            }

            updateMedication(medicalSent.getId(), studentId, medicineName, note);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void createMedication(int studentId, String medicineName, String note) {
        medicalSentViewModel.createMedicalSent(studentId, medicineName, note, selectedImageUri)
            .observe(getViewLifecycleOwner(), success -> {
                if (success != null && success) {
                    Toast.makeText(requireContext(), "Đã gửi yêu cầu", Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    Toast.makeText(requireContext(), "Không thể gửi yêu cầu", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void updateMedication(int id, int studentId, String medicineName, String note) {
        medicalSentViewModel.updateMedicalSent(id, studentId, medicineName, note, selectedImageUri)
            .observe(getViewLifecycleOwner(), success -> {
                if (success != null && success) {
                    Toast.makeText(requireContext(), "Đã cập nhật yêu cầu", Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    Toast.makeText(requireContext(), "Không thể cập nhật yêu cầu", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void confirmDeleteMedication(MedicalSent medicalSent) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa yêu cầu gửi thuốc này?")
            .setPositiveButton("Xóa", (dialog, which) -> {
                medicalSentViewModel.deleteMedicalSent(medicalSent.getId())
                    .observe(getViewLifecycleOwner(), success -> {
                        if (success != null && success) {
                            Toast.makeText(requireContext(), "Đã xóa yêu cầu", Toast.LENGTH_SHORT).show();
                            loadData();
                        } else {
                            Toast.makeText(requireContext(), "Không thể xóa yêu cầu", Toast.LENGTH_SHORT).show();
                        }
                    });
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
