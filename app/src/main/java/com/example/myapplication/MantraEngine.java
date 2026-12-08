package com.example.myapplication;

import java.util.Calendar;

public class MantraEngine {

    public static String getContextualMantra() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        boolean isSunday = (dayOfWeek == Calendar.SUNDAY);

        if(hour >= 5 && hour < 12) {
            return isSunday ? "Let's define the week." : "Let's define the day.";
        }

        else if(hour >= 12 && hour < 18) {
            return isSunday ? "Let's win the week." : "Let's win the day.";
        }

        else if(hour >= 18 && hour < 23) {
            return isSunday ? "Let's review the week." : "Let's review the day.";
        }

        else {
            return "Let's prepare for tomorrow";
        }
    }
}
