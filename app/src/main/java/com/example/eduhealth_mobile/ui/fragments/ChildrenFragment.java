package com.example.eduhealth_mobile.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentChildrenBinding;
import com.example.eduhealth_mobile.models.CreateStudentRequest;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.models.Student;
import com.example.eduhealth_mobile.ui.adapters.ChildrenAdapter;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Children Fragment - Full CRUD for medical records
 */
public class ChildrenFragment extends Fragment {
    private FragmentChildrenBinding binding;
    private GuardianDashboardViewModel viewModel;
    private ChildrenAdapter adapter;
    private PreferencesHelper preferencesHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChildrenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesHelper = new PreferencesHelper(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(GuardianDashboardViewModel.class);

        setupRecyclerView();
        setupSwipeRefresh();
        setupFab();
        loadChildren();
    }

    private void setupRecyclerView() {
        adapter = new ChildrenAdapter();
        binding.childrenRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.childrenRecyclerView.setAdapter(adapter);

        adapter.setClickListener(record -> {
            // Show child details with edit/delete options
            showChildDetailsDialog(record);
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadChildren);
    }

    private void setupFab() {
        binding.fabAddChild.setOnClickListener(v -> showAddChildDialog());
    }

    private void loadChildren() {
        binding.swipeRefreshLayout.setRefreshing(true);
        viewModel.getMedicalRecords().observe(getViewLifecycleOwner(), this::handleChildren);
    }

    private void handleChildren(List<MedicalRecord> children) {
        binding.swipeRefreshLayout.setRefreshing(false);

        if (children != null && !children.isEmpty()) {
            adapter.setChildren(children);
            binding.childrenRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateLayout.setVisibility(View.GONE);
        } else {
            binding.childrenRecyclerView.setVisibility(View.GONE);
            binding.emptyStateLayout.setVisibility(View.VISIBLE);
        }
    }

    private void showAddChildDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_child, null);
        
        EditText nameEdit = dialogView.findViewById(R.id.childNameEditText);
        EditText dobEdit = dialogView.findViewById(R.id.childDobEditText);
        Spinner genderSpinner = dialogView.findViewById(R.id.genderSpinner);
        EditText classEdit = dialogView.findViewById(R.id.classEditText);
        EditText heightEdit = dialogView.findViewById(R.id.heightEditText);
        EditText weightEdit = dialogView.findViewById(R.id.weightEditText);
        EditText bloodTypeEdit = dialogView.findViewById(R.id.bloodTypeEditText);

        // Setup gender spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.gender_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thêm con")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = nameEdit.getText().toString().trim();
                    String dob = dobEdit.getText().toString().trim();
                    String gender = genderSpinner.getSelectedItem().toString();
                    String classField = classEdit.getText().toString().trim();
                    String heightStr = heightEdit.getText().toString().trim();
                    String weightStr = weightEdit.getText().toString().trim();
                    String bloodType = bloodTypeEdit.getText().toString().trim();

                    if (name.isEmpty() || dob.isEmpty() || classField.isEmpty()) {
                        Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double height = heightStr.isEmpty() ? 0 : Double.parseDouble(heightStr);
                    double weight = weightStr.isEmpty() ? 0 : Double.parseDouble(weightStr);

                    createStudent(name, dob, gender, classField, height, weight, bloodType);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void createStudent(String name, String dob, String gender, String classField, 
                               double height, double weight, String bloodType) {
        // Prefer guardianObId if available; fallback to userId (may fail on BE)
        int guardianObId = preferencesHelper.getGuardianObId();

        // Normalize date to API format yyyy-MM-dd
        String apiDob = dob;
        try {
            java.text.SimpleDateFormat displayFmt = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault());
            java.text.SimpleDateFormat apiFmt = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            java.util.Date d = displayFmt.parse(dob);
            if (d != null) apiDob = apiFmt.format(d);
        } catch (Exception ignored) {}

        // Create request
        CreateStudentRequest request = new CreateStudentRequest();
        if (guardianObId > 0) {
            request.setGuardianObId(guardianObId);
        }

        CreateStudentRequest.StudentInfo studentInfo = new CreateStudentRequest.StudentInfo(name, apiDob, gender);
        request.setStudent(studentInfo);

        CreateStudentRequest.MedicalRecordInfo medicalInfo = new CreateStudentRequest.MedicalRecordInfo();
        medicalInfo.setClassField(classField);
        medicalInfo.setHeight(height);
        medicalInfo.setWeight(weight);
        medicalInfo.setBloodType(bloodType);
        medicalInfo.setChronicDiseases(new ArrayList<>());
        medicalInfo.setAllergies(new ArrayList<>());
        request.setMedicalRecord(medicalInfo);

        viewModel.createStudentWithMedicalRecord(request).observe(getViewLifecycleOwner(), response -> {
            if (response != null) {
                Toast.makeText(requireContext(), "Thêm con thành công", Toast.LENGTH_SHORT).show();
                loadChildren();
            } else {
                Toast.makeText(requireContext(), "Thêm con thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChildDetailsDialog(MedicalRecord record) {
        String[] options = {"Xem chi tiết", "Chỉnh sửa", "Xóa"};
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(record.getFullname())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showChildInfo(record);
                            break;
                        case 1:
                            showEditChildDialog(record);
                            break;
                        case 2:
                            confirmDeleteChild(record);
                            break;
                    }
                })
                .show();
    }

    private void showChildInfo(MedicalRecord record) {
        StringBuilder info = new StringBuilder();
        info.append("Họ tên: ").append(record.getFullname()).append("\n");
        info.append("Lớp: ").append(record.getClassField()).append("\n");
        info.append("Chiều cao: ").append(record.getHeight()).append(" cm\n");
        info.append("Cân nặng: ").append(record.getWeight()).append(" kg\n");
        if (record.getBloodType() != null) {
            info.append("Nhóm máu: ").append(record.getBloodType()).append("\n");
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thông tin chi tiết")
                .setMessage(info.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void showEditChildDialog(MedicalRecord record) {
        // Similar to add dialog but pre-filled with existing data
        Toast.makeText(requireContext(), "Chức năng đang phát triển", Toast.LENGTH_SHORT).show();
    }

    private void confirmDeleteChild(MedicalRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa hồ sơ của " + record.getFullname() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    viewModel.deleteMedicalRecord(record.getMedicalRecordId()).observe(getViewLifecycleOwner(), success -> {
                        if (Boolean.TRUE.equals(success)) {
                            Toast.makeText(requireContext(), "Xóa thành công", Toast.LENGTH_SHORT).show();
                            loadChildren();
                        } else {
                            Toast.makeText(requireContext(), "Xóa thất bại", Toast.LENGTH_SHORT).show();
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
