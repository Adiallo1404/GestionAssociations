package gestionAssociations.services;

import gestionAssociations.dto.EmailCodeDto;

public interface EmailCodeService {

    /**
     * Generates a verification code for the given email address and sends it.
     * If a code already exists for this email, it is replaced by a new one.
     *
     * @param email the email address to send the code to
     * @return the generated email code
     */
    EmailCodeDto generateCode(String email);

    /**
     * Verifies the given code for the given email address.
     * Throws an exception if the code is invalid or has expired.
     *
     * @param email the email address
     * @param code  the verification code to validate
     * @return the validated email code
     */
    EmailCodeDto verifyCode(String email, String code);

    /**
     * Deletes all expired verification codes.
     * Intended to be called by a scheduled task for periodic cleanup.
     */
    void deleteExpiredCodes();
}