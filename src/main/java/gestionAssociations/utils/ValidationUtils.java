package gestionAssociations.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

@UtilityClass
public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{8,15}$");

    public boolean isValidEmail(String email) {
        return StringUtils.isNotBlank(email)
                && EMAIL_PATTERN.matcher(email).matches();
    }

    public void validateEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
    }

    public boolean isValidPhone(String phone) {
        // Phone is optional — blank values are considered valid
        return StringUtils.isBlank(phone)
                || PHONE_PATTERN.matcher(phone).matches();
    }

    public void validatePhone(String phone) {
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number: " + phone);
        }
    }
}