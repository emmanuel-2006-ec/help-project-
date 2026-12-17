package com.police.ops.service;

import com.police.ops.db.DataStore;
import com.police.ops.model.Models.*;
import java.time.LocalDateTime;
import java.util.*;

public class PoliceService {

    public final DataStore repo = DataStore.create();
    public User currentUser;

    // ---------- AUTH ----------
    public User login(String username, String password) {
        if (username == null || password == null) return null;
        String u = username.trim();
        for (User usr : repo.users) {
            if (usr.username.equalsIgnoreCase(u) && usr.password.equals(password)) {
                currentUser = usr;
                return usr;
            }
        }
        return null;
    }

    public void logout() { currentUser = null; }

    // ---------- ID GENERATORS ----------
    public String nextObNumber() {
        return String.format("OB-%d-%03d",
                java.time.Year.now().getValue(), repo.obEntries.size() + 1);
    }

    public String nextCaseNumber() {
        return String.format("CASE-%d-%03d",
                java.time.Year.now().getValue(), repo.cases.size() + 1);
    }

    public String nextEvidenceCode() {
        return String.format("EVD-%03d", repo.evidence.size() + 1);
    }

    // ---------- OB ENTRY ----------
    public ObEntry addOb(String date, String rn, String rp, String loc,
                         String cat, String desc, String off, String status) {
        int id = repo.obEntries.size() + 1;
        ObEntry e = new ObEntry(id, nextObNumber(), date, rn, rp, loc,
                cat, desc, off, status);
        repo.obEntries.add(e);
        return e;
    }

    // ---------- CASE ----------
    public CaseRecord addCase(String obNo, String title, String type,
                              String pr, String st, String lead) {
        int id = repo.cases.size() + 1;
        String today = LocalDateTime.now().toString().substring(0, 10);
        CaseRecord c = new CaseRecord(id, nextCaseNumber(), obNo, title,
                type, pr, st, lead, today, today);
        repo.cases.add(c);
        return c;
    }

    public boolean updateCaseStatus(int id, String newStatus) {
        for (CaseRecord c : repo.cases) {
            if (c.id == id) {
                c.status = newStatus;
                c.updatedDate = LocalDateTime.now().toString().substring(0, 10);
                return true;
            }
        }
        return false;
    }

    // ---------- SUSPECT ----------
    public Suspect addSuspect(String fullName, String alias, int age,
                              String gender, String address, String phone,
                              String caseNo, String custody) {
        int id = repo.suspects.size() + 1;
        Suspect s = new Suspect(id, fullName, alias, age, gender, address,
                phone, caseNo, custody);
        repo.suspects.add(s);
        return s;
    }

    // ---------- EVIDENCE ----------
    public Evidence addEvidence(String type, String caseNo, String desc,
                                String by, String date, String location) {
        int id = repo.evidence.size() + 1;
        Evidence e = new Evidence(id, nextEvidenceCode(), type, caseNo, desc,
                by, date, location);
        repo.evidence.add(e);
        return e;
    }

    // ---------- SEARCH ----------
    public List<SearchItem> search(String q) {
        String s = (q == null) ? "" : q.toLowerCase().trim();
        List<SearchItem> out = new ArrayList<>();
        if (s.isEmpty()) return out;

        for (ObEntry o : repo.obEntries) {
            String hay = (o.obNumber + o.reporterName + o.category +
                    o.description + o.location + o.officerAssigned).toLowerCase();
            if (hay.contains(s))
                out.add(new SearchItem("OB ENTRY", o.obNumber,
                        o.reporterName + " - " + o.category, o.status));
        }
        for (CaseRecord c : repo.cases) {
            String hay = (c.caseNumber + c.title + c.crimeType +
                    c.leadInvestigator + c.status).toLowerCase();
            if (hay.contains(s))
                out.add(new SearchItem("CASE", c.caseNumber,
                        c.title + " (" + c.priority + ")", c.status));
        }
        for (Suspect sp : repo.suspects) {
            String hay = (sp.fullName + sp.alias + sp.caseNumber +
                    sp.custodyStatus).toLowerCase();
            if (hay.contains(s))
                out.add(new SearchItem("SUSPECT", sp.fullName,
                        "Alias: " + sp.alias + " | Case: " + sp.caseNumber,
                        sp.custodyStatus));
        }
        for (Evidence e : repo.evidence) {
            String hay = (e.evidenceCode + e.caseNumber + e.description +
                    e.storageLocation).toLowerCase();
            if (hay.contains(s))
                out.add(new SearchItem("EVIDENCE", e.evidenceCode,
                        e.description + " | Case: " + e.caseNumber,
                        e.evidenceType));
        }
        return out;
    }

    // ---------- REPORTS ----------
    public String generateReport(String type, String stationName) {
        StringBuilder sb = new StringBuilder();
        String bar = "====================================================\n";
        sb.append(bar);
        sb.append(stationName.toUpperCase()).append(" - DAILY OPERATIONS REPORT\n");
        sb.append("Report Type : ").append(type).append("\n");
        sb.append("Generated   : ").append(LocalDateTime.now()).append("\n");
        sb.append("Generated By: ").append(currentUser != null
                ? currentUser.fullName : "System").append("\n");
        sb.append("Team        : Chikondi (Frontend/Lead) | Jose (Backend) | "
                + "Wanangwa (Database) | Emmie (QA/Docs)\n");
        sb.append(bar).append("\n");

        if (type.contains("Daily")) {
            sb.append("OB ENTRIES (").append(repo.obEntries.size()).append(")\n");
            for (ObEntry o : repo.obEntries)
                sb.append(" - ").append(o.obNumber).append(" | ")
                  .append(o.category).append(" | ").append(o.status)
                  .append(" | Officer: ").append(o.officerAssigned).append("\n");
            sb.append("\nACTIVE CASES\n");
            for (CaseRecord c : repo.cases)
                if (!c.status.equalsIgnoreCase("Closed"))
                    sb.append(" - ").append(c.caseNumber).append(" | ")
                      .append(c.title).append(" | ").append(c.status).append("\n");
        } else if (type.contains("Case Status")) {
            for (CaseRecord c : repo.cases)
                sb.append(c.caseNumber).append(" | ").append(c.title)
                  .append(" | Type: ").append(c.crimeType)
                  .append(" | Priority: ").append(c.priority)
                  .append(" | Status: ").append(c.status)
                  .append(" | Lead: ").append(c.leadInvestigator).append("\n");
        } else {
            sb.append("SUSPECTS\n");
            for (Suspect sp : repo.suspects)
                sb.append(" - ").append(sp.fullName).append(" (").append(sp.alias)
                  .append(") | Case: ").append(sp.caseNumber)
                  .append(" | Custody: ").append(sp.custodyStatus).append("\n");
            sb.append("\nEVIDENCE\n");
            for (Evidence e : repo.evidence)
                sb.append(" - ").append(e.evidenceCode).append(" | ")
                  .append(e.evidenceType).append(" | Case: ").append(e.caseNumber)
                  .append(" | Location: ").append(e.storageLocation).append("\n");
        }
        sb.append("\n----------------------------------------------------\n");
        sb.append("Prepared for Project Team: Chikondi, Jose, Wanangwa, Emmie\n");
        return sb.toString();
    }
}
