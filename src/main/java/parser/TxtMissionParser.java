package parser;

import model.Mission;
import model.Sorcerer;
import model.Technique;
import model.MissionOutcome;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.*;

public class TxtMissionParser implements MissionParser {
    
    @Override
    public Mission parse(String content) throws Exception {
        Mission mission = new Mission();
        String[] lines = content.split("\n");
        
        Map<Integer, Sorcerer> sorcererMap = new HashMap<>();
        Map<Integer, Technique> techniqueMap = new HashMap<>();
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            if (line.startsWith("missionId:")) {
                mission.setMissionId(line.substring(10).trim());
            } else if (line.startsWith("date:")) {
                mission.setDate(line.substring(5).trim());
            } else if (line.startsWith("location:")) {
                mission.setLocation(line.substring(9).trim());
            } else if (line.startsWith("outcome:")) {
                String outcomeStr = line.substring(8).trim();
                switch (outcomeStr.toUpperCase()) {
                    case "SUCCESS":
                        mission.setOutcome(MissionOutcome.SUCCESS);
                        break;
                    case "FAILURE":
                        mission.setOutcome(MissionOutcome.FAILURE);
                        break;
                    default:
                        mission.setOutcome(MissionOutcome.IN_PROGRESS);
                }
            } else if (line.startsWith("damageCost:")) {
                mission.setDamageCost(Integer.parseInt(line.substring(11).trim()));
            } else if (line.startsWith("curse.name:")) {
                mission.setCurseName(line.substring(11).trim());
            } else if (line.startsWith("curse.threatLevel:")) {
                mission.setThreatLevel(line.substring(18).trim());
            } else if (line.startsWith("note:")) {
                mission.setComment(line.substring(5).trim());
            } else if (line.matches("sorcerer\\[\\d+\\]\\.name:.*")) {
                Pattern p = Pattern.compile("sorcerer\\[(\\d+)\\]\\.name:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    String name = m.group(2).trim();
                    if (!sorcererMap.containsKey(idx)) {
                        sorcererMap.put(idx, new Sorcerer(name, ""));
                    } else {
                        sorcererMap.get(idx).setName(name);
                    }
                }
            } else if (line.matches("sorcerer\\[\\d+\\]\\.rank:.*")) {
                Pattern p = Pattern.compile("sorcerer\\[(\\d+)\\]\\.rank:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    String rank = m.group(2).trim();
                    if (!sorcererMap.containsKey(idx)) {
                        sorcererMap.put(idx, new Sorcerer("", rank));
                    } else {
                        sorcererMap.get(idx).setRank(rank);
                    }
                }
            } else if (line.matches("technique\\[\\d+\\]\\.name:.*")) {
                Pattern p = Pattern.compile("technique\\[(\\d+)\\]\\.name:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    String name = m.group(2).trim();
                    if (!techniqueMap.containsKey(idx)) {
                        techniqueMap.put(idx, new Technique(name, "", "", 0));
                    } else {
                        techniqueMap.get(idx).setName(name);
                    }
                }
            } else if (line.matches("technique\\[\\d+\\]\\.type:.*")) {
                Pattern p = Pattern.compile("technique\\[(\\d+)\\]\\.type:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    String type = m.group(2).trim();
                    if (!techniqueMap.containsKey(idx)) {
                        techniqueMap.put(idx, new Technique("", type, "", 0));
                    } else {
                        techniqueMap.get(idx).setType(type);
                    }
                }
            } else if (line.matches("technique\\[\\d+\\]\\.owner:.*")) {
                Pattern p = Pattern.compile("technique\\[(\\d+)\\]\\.owner:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    String owner = m.group(2).trim();
                    if (!techniqueMap.containsKey(idx)) {
                        techniqueMap.put(idx, new Technique("", "", owner, 0));
                    } else {
                        techniqueMap.get(idx).setOwner(owner);
                    }
                }
            } else if (line.matches("technique\\[\\d+\\]\\.damage:.*")) {
                Pattern p = Pattern.compile("technique\\[(\\d+)\\]\\.damage:(.*)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    int idx = Integer.parseInt(m.group(1));
                    int damage = Integer.parseInt(m.group(2).trim());
                    if (!techniqueMap.containsKey(idx)) {
                        techniqueMap.put(idx, new Technique("", "", "", damage));
                    } else {
                        techniqueMap.get(idx).setDamage(damage);
                    }
                }
            }
        }
        
        for (Sorcerer s : sorcererMap.values()) {
            mission.addSorcerer(s);
        }
        
        for (Technique t : techniqueMap.values()) {
            mission.addTechnique(t);
        }
        
        return mission;
    }
    
   
    public String getSupportedFormat() {
        return "TXT";
    }
}
