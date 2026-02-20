package io.github.kkm237.exception;

public abstract class ExceptionType {

    private ExceptionType() {}

    public static final String SEMICOLON = ";";
    public static final String SPACE = " ";

    // Not found

    public static final String ERROR_MESSAGE_LODGING_NOT_FOUND = "Lodging Not Found";
    public static final String ERROR_MESSAGE_FILE_NOT_FOUND = "File Not Found";
    public static final String ERROR_MESSAGE_DOCUMENT_NOT_FOUND = "Document Not Found";
    public static final String ERROR_MESSAGE_HOME_STEAD_NOT_FOUND = "Property Not Found";
    public static final String ERROR_MESSAGE_APP_USER_NOT_FOUND = "AppUser Not Found";
    public static final String ERROR_MESSAGE_SOMETHING_WHEN_WRONG = "Something when wrong 😴";
    public static final String ERROR_EMAIL_ALREADY_IN_USE = "Email Already In Use !";
    public static final String ERROR_ACTIVATION_CODE_IS_EXPIRED = "Le jeton d'activation a expiré." +System.lineSeparator() +" Un nouveau jeton a été envoyé à la même adresse email";

    // Not Allowed

    public static final String ERROR_MESSAGE_DOCUMENT_TYPE_NOT_ALLOWED = "ce type de document n'est pas autorisé";

}
