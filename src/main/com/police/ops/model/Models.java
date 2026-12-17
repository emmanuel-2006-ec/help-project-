package com.police.ops.model;

public class Models {

    public static class User {
        public int id;
        public String username, password, fullName, role, badgeNo;

        public User(int id, String username, String password,
                    String fullName, String role, String badgeNo) {
            this.id = id;
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.role = role;
            this.badgeNo = badgeNo;
        }
    }

    public static class ObEntry {
        public int id;
        public String obNumber, incidentDate, reporterName, reporterPhone,
                location, category, description, officerAssigned, status;

        public ObEntry(int id, String obNumber, String incidentDate,
                       String reporterName, String reporterPhone, String location,
                       String category, String description,
                       String officerAssigned, String status) {
            this.id = id;
            this.obNumber = obNumber;
            this.incidentDate = incidentDate;
            this.reporterName = reporterName;
            this.reporterPhone = reporterPhone;
            this.location = location;
            this.category = category;
            this.description = description;
            this.officerAssigned = officerAssigned;
            this.status = status;
        }
    }

    public static class CaseRecord {
        public int id;
        public String caseNumber, obNumber, title, crimeType,
                priority, status, leadInvestigator, openedDate, updatedDate;

        public CaseRecord(int id, String caseNumber, String obNumber,
                          String title, String crimeType, String priority,
                          String status, String leadInvestigator,
                          String openedDate, String updatedDate) {
            this.id = id;
            this.caseNumber = caseNumber;
            this.obNumber = obNumber;
            this.title = title;
            this.crimeType = crimeType;
            this.priority = priority;
            this.status = status;
            this.leadInvestigator = leadInvestigator;
            this.openedDate = openedDate;
            this.updatedDate = updatedDate;
        }
    }

    public static class Suspect {
        public int id, age;
        public String fullName, alias, gender, address, phone,
                caseNumber, custodyStatus;

        public Suspect(int id, String fullName, String alias, int age,
                       String gender, String address, String phone,
                       String caseNumber, String custodyStatus) {
            this.id = id;
            this.fullName = fullName;
            this.alias = alias;
            this.age = age;
            this.gender = gender;
            this.address = address;
            this.phone = phone;
            this.caseNumber = caseNumber;
            this.custodyStatus = custodyStatus;
        }
    }

    public static class Evidence {
        public int id;
        public String evidenceCode, evidenceType, caseNumber, description,
                collectedBy, collectedDate, storageLocation;

        public Evidence(int id, String evidenceCode, String evidenceType,
                        String caseNumber, String description, String collectedBy,
                        String collectedDate, String storageLocation) {
            this.id = id;
            this.evidenceCode = evidenceCode;
            this.evidenceType = evidenceType;
            this.caseNumber = caseNumber;
            this.description = description;
            this.collectedBy = collectedBy;
            this.collectedDate = collectedDate;
            this.storageLocation = storageLocation;
        }
    }

    public static class SearchItem {
        public String type, reference, summary, status;

        public SearchItem(String type, String reference,
                          String summary, String status) {
            this.type = type;
            this.reference = reference;
            this.summary = summary;
            this.status = status;
        }
    }
}
