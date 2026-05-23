package parser;

import model.Mission;
import model.Sorcerer;
import model.Technique;
import model.MissionOutcome;

import org.json.JSONArray;
import org.json.JSONObject;

public class JsonMissionParser implements MissionParser {
    
    
    public Mission parse(String content) throws Exception {
        JSONObject json = new JSONObject(content);
        Mission mission = new Mission();
        
        mission.setMissionId(json.optString("missionId", ""));
        mission.setDate(json.optString("date", ""));
        mission.setLocation(json.optString("location", ""));
        mission.setDamageCost(json.optInt("damageCost", 0));
        
        if (json.has("comment")) {
            mission.setComment(json.optString("comment", ""));
        }
        
        String outcomeStr = json.optString("outcome", "");
        switch (outcomeStr.toUpperCase()) {
            case "SUCCESS":
                mission.setOutcome(MissionOutcome.SUCCESS);
                break;
            case "FAILURE":
                mission.setOutcome(MissionOutcome.FAILURE);
                break;
            case "PARTIAL":
                mission.setOutcome(MissionOutcome.PARTIAL);
                break;
            default:
                mission.setOutcome(MissionOutcome.IN_PROGRESS);
        }
        
        if (json.has("curse")) {
            JSONObject curse = json.getJSONObject("curse");
            mission.setCurseName(curse.optString("name", ""));
            mission.setThreatLevel(curse.optString("threatLevel", ""));
        }
        
        if (json.has("sorcerers")) {
            JSONArray sorcerers = json.getJSONArray("sorcerers");
            for (int i = 0; i < sorcerers.length(); i++) {
                JSONObject s = sorcerers.getJSONObject(i);
                mission.addSorcerer(new Sorcerer(
                    s.optString("name", ""),
                    s.optString("rank", "")
                ));
            }
        }
        
        if (json.has("techniques")) {
            JSONArray techniques = json.getJSONArray("techniques");
            for (int i = 0; i < techniques.length(); i++) {
                JSONObject t = techniques.getJSONObject(i);
                mission.addTechnique(new Technique(
                    t.optString("name", ""),
                    t.optString("type", ""),
                    t.optString("owner", ""),
                    t.optInt("damage", 0)
                ));
            }
        }
        
        return mission;
    }
    

    public String getSupportedFormat() {
        return "JSON";
    }
}