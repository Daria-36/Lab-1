package model;

public enum MissionOutcome {
    SUCCESS("Успех"),
    FAILURE("Провал"),
    PARTIAL("Частичный успех"),
    IN_PROGRESS("В процессе");
    
    private final String displayName;
    
    MissionOutcome(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}