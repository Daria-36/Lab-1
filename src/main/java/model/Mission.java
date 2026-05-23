package model;

import java.util.ArrayList;
import java.util.List;

public class Mission {
    private String missionId;
    private String date;
    private String location;
    private MissionOutcome outcome;
    private int damageCost;
    private String curseName;
    private String threatLevel;
    private String comment;
    private List<Sorcerer> sorcerers;
    private List<Technique> techniques;
    
    public Mission() {
        this.sorcerers = new ArrayList<>();
        this.techniques = new ArrayList<>();
    }
    
    public String getMissionId() { return missionId; }
    public String getDate() { return date; }
    public String getLocation() { return location; }
    public MissionOutcome getOutcome() { return outcome; }
    public int getDamageCost() { return damageCost; }
    public String getCurseName() { return curseName; }
    public String getThreatLevel() { return threatLevel; }
    public String getComment() { return comment; }
    public List<Sorcerer> getSorcerers() { return sorcerers; }
    public List<Technique> getTechniques() { return techniques; }
    
    public void setMissionId(String missionId) { this.missionId = missionId; }
    public void setDate(String date) { this.date = date; }
    public void setLocation(String location) { this.location = location; }
    public void setOutcome(MissionOutcome outcome) { this.outcome = outcome; }
    public void setDamageCost(int damageCost) { this.damageCost = damageCost; }
    public void setCurseName(String curseName) { this.curseName = curseName; }
    public void setThreatLevel(String threatLevel) { this.threatLevel = threatLevel; }
    public void setComment(String comment) { this.comment = comment; }
    public void setSorcerers(List<Sorcerer> sorcerers) { this.sorcerers = sorcerers; }
    public void setTechniques(List<Technique> techniques) { this.techniques = techniques; }
    
    public void addSorcerer(Sorcerer sorcerer) {
        this.sorcerers.add(sorcerer);
    }
    
    public void addTechnique(Technique technique) {
        this.techniques.add(technique);
    }
    
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("=".repeat(60)).append("\n");
        report.append("ОТЧЁТ О МИССИИ\n");
        report.append("=".repeat(60)).append("\n\n");
        
        report.append("ID миссии: ").append(missionId).append("\n");
        report.append("Дата: ").append(date).append("\n");
        report.append("Место: ").append(location).append("\n");
        report.append("Проклятие: ").append(curseName).append("\n");
        report.append("Уровень угрозы: ").append(threatLevel).append("\n");
        report.append("Результат: ").append(outcome != null ? outcome.getDisplayName() : "Не указан").append("\n");
        report.append("Ущерб: ").append(String.format("%,d", damageCost)).append(" йен\n");
        
        if (comment != null && !comment.isEmpty()) {
            report.append("Комментарий: ").append(comment).append("\n");
        }
        
        report.append("\nУчастники (").append(sorcerers.size()).append("):\n");
        report.append("-".repeat(40)).append("\n");
        for (Sorcerer s : sorcerers) {
            report.append("  ").append(s).append("\n");
        }
        
        if (!techniques.isEmpty()) {
            report.append("\nПроклятые техники (").append(techniques.size()).append("):\n");
            report.append("-".repeat(40)).append("\n");
            for (Technique t : techniques) {
                report.append("  ").append(t).append("\n");
            }
        }
        
        report.append("\n").append("=".repeat(60)).append("\n");
        return report.toString();
    }
}
