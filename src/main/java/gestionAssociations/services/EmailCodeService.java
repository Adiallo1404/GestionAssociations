package gestionAssociations.services;

import gestionAssociations.dto.EmailCodeDto;

public interface EmailCodeService {

    EmailCodeDto generateCode(String email);

    EmailCodeDto verifyCode(String email, String code);

    EmailCodeDto deleteExpiredCodes();
}
