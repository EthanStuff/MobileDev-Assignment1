package com.example.brisbane_ethan_s2531013.parser;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import com.example.brisbane_ethan_s2531013.models.TrafficSituation;

public class TrafficParser {

    private static final String XSI_NAMESPACE =
            "http://www.w3.org/2001/XMLSchema-instance";

    public List<TrafficSituation> parse(String xmlData, String category) throws XmlPullParserException, IOException {

        List<TrafficSituation> situations = new ArrayList<>();

        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();

        factory.setNamespaceAware(true);

        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xmlData));

        TrafficSituation currentSituation = null;

        // Track which part of the location is being read
        String currentEndpoint = null;

        boolean insideComment = false;
        boolean insideIlc = false;
        boolean insideName = false;

        int event = parser.getEventType();

        while (event != XmlPullParser.END_DOCUMENT) {

            String tagName = parser.getName();

            if (event == XmlPullParser.START_TAG) {

                // A new traffic record has started
                if ("situationRecord".equals(tagName)) {

                    currentSituation = new TrafficSituation();
                    currentSituation.setId(parser.getAttributeValue(null, "id"));
                    currentSituation.setCategory(category);
                    currentSituation.setRecordType(parser.getAttributeValue(XSI_NAMESPACE, "type"));
                }
                else if (currentSituation != null) {
                    // Track nested XML sections
                    if ("generalPublicComment".equals(tagName)) {
                        insideComment = true;
                    }
                    else if ("ilc".equals(tagName)) {
                        insideIlc = true;
                    }
                    else if ("name".equals(tagName)) {
                        insideName = true;
                    }
                    else if ("from".equals(tagName)) {
                        currentEndpoint = "from";
                    }
                    else if ("to".equals(tagName)) {
                        currentEndpoint = "to";
                    }
                    // Extract text values
                    else if ("value".equals(tagName)) {
                        String value = parser.nextText().trim();

                        if (insideComment && currentSituation.getDescription() == null) {

                            currentSituation.setDescription(value);

                        }

                        else if (insideIlc && currentSituation.getRoadName() == null) {

                            currentSituation.setRoadName(value);

                        }

                        else if (insideName && currentSituation.getRoadName() == null) {

                            currentSituation.setRoadName(value);

                        }
                    }

                    else if ("overallStartTime".equals(tagName)) {

                        currentSituation.setStartTime(parser.nextText().trim());

                    }

                    else if ("overallEndTime".equals(tagName)) {

                        currentSituation.setEndTime(parser.nextText().trim());

                    }

                    else if ("tpegDirection".equals(tagName)) {

                        currentSituation.setDirection(parser.nextText().trim());

                    }

                    // Extract coordinates
                    else if ("latitude".equals(tagName)) {

                        double latitude = Double.parseDouble(parser.nextText().trim());

                        if ("from".equals(currentEndpoint)) {

                            currentSituation.setFromLatitude(latitude);

                        }
                        else if ("to".equals(currentEndpoint)) {

                            currentSituation.setToLatitude(latitude);

                        }
                    }

                    else if ("longitude".equals(tagName)) {

                        double longitude = Double.parseDouble(parser.nextText().trim());

                        if ("from".equals(currentEndpoint)) {

                            currentSituation.setFromLongitude(longitude);

                        }
                        else if ("to".equals(currentEndpoint)) {

                            currentSituation.setToLongitude(longitude);

                        }
                    }

                    // Extract event-specific information
                    else if ("abnormalTrafficType".equals(tagName) || "obstructionType".equals(tagName) || "vehicleObstructionType".equals(tagName) || "roadOrCarriagewayOrLaneManagementType".equals(tagName)) {

                        currentSituation.setSpecificType(parser.nextText().trim());

                    }

                    else if ("delaysType".equals(tagName)) {

                        currentSituation.setDelayType(parser.nextText().trim());

                    }

                    else if ("roadMaintenanceType".equals(tagName)) {

                        currentSituation.setRoadMaintenanceType(parser.nextText().trim());
                        currentSituation.setSpecificType(currentSituation.getRoadMaintenanceType());

                    }
                }
            }

            else if (event == XmlPullParser.END_TAG) {

                if ("generalPublicComment".equals(tagName)) {
                    insideComment = false;
                }

                else if ("ilc".equals(tagName)) {
                    insideIlc = false;
                }

                else if ("name".equals(tagName)) {
                    insideName = false;
                }

                else if ("from".equals(tagName) || "to".equals(tagName)) {

                    currentEndpoint = null;

                }

                // The record is complete
                else if ("situationRecord".equals(tagName) && currentSituation != null) {

                    situations.add(currentSituation);
                    currentSituation = null;

                    insideComment = false;
                    insideIlc = false;
                    insideName = false;
                    currentEndpoint = null;
                }
            }

            event = parser.next();
        }

        return situations;
    }
}

