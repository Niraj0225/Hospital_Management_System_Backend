package com.hms.Appointment.utility;

import java.util.List;

public class StringListConverter {

    public static String converterListToString(List<String> list){
        if (list==null || list.isEmpty()){
            return "";
        }
        return String.join(",", list);
    }

    public static List<String> convertStringToList(String str){
        if (str==null || str.isEmpty()){
            return List.of();
        }
        return List.of(str.split(","));
    }
}
