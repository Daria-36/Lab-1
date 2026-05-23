package parser;

import model.Mission;
import model.Sorcerer;
import model.Technique;
import model.MissionOutcome;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;

public class XmlMissionParser implements MissionParser {
    
    
    public Mission parse(String content) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document doc = factory.newDocumentBuilder().parse(new ByteArrayInputStream(content.getBytes()));
        doc.getDocumentElement().normalize();
        
        Mission mission = new Mission();
        
        mission.setMissionId(getTagValue("missionId", doc));
        mission.setDate(getTagValue("date", doc));
        mission.setLocation(getTagValue("location", doc));
        mission.setDamageCost(Integer.parseInt(getTagValue("damageCost", doc)));
        
        String outcomeStr = getTagValue("outcome", doc);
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
        
        NodeList curseNodes = doc.getElementsByTagName("curse");
        if (curseNodes.getLength() > 0) {
            Element curse = (Element) curseNodes.item(0);
            mission.setCurseName(getElementValue(curse, "name"));
            mission.setThreatLevel(getElementValue(curse, "threatLevel"));
        }
        
        NodeList sorcererNodes = doc.getElementsByTagName("sorcerer");
        for (int i = 0; i < sorcererNodes.getLength(); i++) {
            Element s = (Element) sorcererNodes.item(i);
            mission.addSorcerer(new Sorcerer(
                getElementValue(s, "name"),
                getElementValue(s, "rank")
            ));
        }
        
        NodeList techniqueNodes = doc.getElementsByTagName("technique");
        for (int i = 0; i < techniqueNodes.getLength(); i++) {
            Element t = (Element) techniqueNodes.item(i);
            mission.addTechnique(new Technique(
                getElementValue(t, "name"),
                getElementValue(t, "type"),
                getElementValue(t, "owner"),
                Integer.parseInt(getElementValue(t, "damage"))
            ));
        }
        
        String comment = getTagValue("comment", doc);
        if (!comment.isEmpty()) {
            mission.setComment(comment);
        }
        
        return mission;
    }
    
    private String getTagValue(String tag, Document doc) {
        NodeList list = doc.getElementsByTagName(tag);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getFirstChild().getNodeValue();
        }
        return "";
    }
    
    private String getElementValue(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getFirstChild().getNodeValue();
        }
        return "";
    }
    
    public String getSupportedFormat() {
        return "XML";
    }
}