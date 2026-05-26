package lt.passwordmanager;

public class PasswordEntry {
    public String title;
    public String encryptedPassword;
    public String url;
    public String notes;

    public PasswordEntry(String title, String encryptedPassword, String url, String notes) {
        this.title = title;
        this.encryptedPassword = encryptedPassword;
        this.url = url;
        this.notes = notes;
    }
}

