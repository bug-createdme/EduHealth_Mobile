package com.example.eduhealth_mobile.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class để format date/time
 */
public class DateUtils {
    
    // Parse date from API format to display format
    public static String formatDate(String dateString) {
        if (dateString == null || dateString.isEmpty()) {
            return "";
        }
        
        try {
            SimpleDateFormat apiFormat = new SimpleDateFormat(Constants.DATE_FORMAT_API, Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat(Constants.DATE_FORMAT_DISPLAY, Locale.getDefault());
            Date date = apiFormat.parse(dateString);
            return date != null ? displayFormat.format(date) : dateString;
        } catch (ParseException e) {
            e.printStackTrace();
            return dateString;
        }
    }
    
    // Parse datetime from API to display format
    public static String formatDateTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return "";
        }
        
        try {
            // API format: "2024-03-15T10:30:00Z"
            SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            SimpleDateFormat displayFormat = new SimpleDateFormat(Constants.DATETIME_FORMAT_DISPLAY, Locale.getDefault());
            Date date = apiFormat.parse(dateTimeString);
            return date != null ? displayFormat.format(date) : dateTimeString;
        } catch (ParseException e) {
            e.printStackTrace();
                return dateTimeString;
        }
    }
    
    // Calculate age from date of birth
    public static int calculateAge(String dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return 0;
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_FORMAT_API, Locale.getDefault());
            Date birthDate = sdf.parse(dateOfBirth);
            if (birthDate == null) return 0;
            
            Date today = new Date();
            long diff = today.getTime() - birthDate.getTime();
            return (int) (diff / (365L * 24 * 60 * 60 * 1000));
        } catch (ParseException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // Get relative time (e.g., "2 giờ trước", "1 ngày trước")
    public static String getRelativeTime(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return "";
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
            Date date = sdf.parse(dateTimeString);
            if (date == null) return formatDateTime(dateTimeString);
            
            Date now = new Date();
            long diff = now.getTime() - date.getTime();
            
            long seconds = diff / 1000;
            long minutes = seconds / 60;
            long hours = minutes / 60;
            long days = hours / 24;
            
            if (seconds < 60) {
                return "Vừa xong";
            } else if (minutes < 60) {
                return minutes + " phút trước";
            } else if (hours < 24) {
                return hours + " giờ trước";
            } else if (days < 7) {
                return days + " ngày trước";
            } else {
                return formatDateTime(dateTimeString);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            return formatDateTime(dateTimeString);
        }
    }
}
