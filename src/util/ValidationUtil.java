package util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Reusable validation rules used by services and console input. */
public final class ValidationUtil {
    private ValidationUtil() { }
    public static String requireText(String value,String field){if(value==null||value.trim().isEmpty())throw new IllegalArgumentException(field+" is required.");return value.trim();}
    public static void email(String value){if(value==null||!value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))throw new IllegalArgumentException("Enter a valid email address.");}
    public static void cgpa(double value){if(value<0||value>10||Double.isNaN(value))throw new IllegalArgumentException("CGPA must be between 0 and 10.");}
    public static void positive(double value,String field){if(value<0||Double.isNaN(value)||Double.isInfinite(value))throw new IllegalArgumentException(field+" cannot be negative.");}
    public static void nonNegative(int value,String field){if(value<0)throw new IllegalArgumentException(field+" cannot be negative.");}
    public static void date(String value){try{LocalDate.parse(requireText(value,"Date"));}catch(DateTimeParseException ex){throw new IllegalArgumentException("Date must use YYYY-MM-DD format.");}}
    public static void oneOf(String value,String field,String... allowed){for(String option:allowed)if(option.equalsIgnoreCase(value))return;throw new IllegalArgumentException("Invalid "+field+".");}
    public static void listHasText(List<String> values,String field){if(values==null||values.isEmpty())throw new IllegalArgumentException("Provide at least one "+field+".");for(String v:values)requireText(v,field);}
}
