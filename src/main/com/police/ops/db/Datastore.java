package com.police.ops.db;

import com.police.ops.model.Models.*;
import java.util.*;

public class DataStore {

    public final List<User> users = new ArrayList<>();
    public final List<ObEntry> obEntries = new ArrayList<>();
    public final List<CaseRecord> cases = new ArrayList<>();
    public final List<Suspect> suspects = new ArrayList<>();
    public final List<Evidence> evidence = new ArrayList<>();

    public String dbMode = "LOCAL IN-MEMORY STORE (Schema: database/schema_mysql.sql)";

    public static DataStore create() {
        return seeded();
    }

    private static DataStore seeded() {
        DataStore ds = new DataStore();

        // ---- USERS (project team accounts) ----
        ds.users.add(new User(1, "chikondi", "admin123",
                "Chikondi Banda", "Administrator / Frontend Lead", "PS-001"));
        ds.users.add(new User(2, "jose", "jose123",
                "Jose Phiri", "Investigator / Backend Dev", "PS-002"));
        ds.users.add(new User(3, "wanangwa", "wanangwa123",
                "Wanangwa Tembo", "Records Officer / Database Dev", "PS-003"));
        ds.users.add(new User(4, "emmie", "emmie123",
                "Emmie Mwale", "QA & Documentation Officer", "PS-004"));

        // ---- OB ENTRIES ----
        ds.obEntries.add(new ObEntry(1, "OB-2026-001", "2026-02-10 09:30",
                "John Banda", "0991112223", "Area 18 Sector 2", "Theft",
                "Reported stolen motorcycle from market",
                "Jose Phiri", "Converted to Case"));
        ds.obEntries.add(new ObEntry(2, "OB-2026-002", "2026-02-11 14:15",
                "Mary Phiri", "0884445556", "Central Market", "Fraud",
                "Mobile money fraud complaint",
                "Wanangwa Tembo", "Under Review"));
        ds.obEntries.add(new ObEntry(3, "OB-2026-003", "2026-02-12 08:00",
                "Peter Mwale", "0977778888", "Kamuzu Road", "Assault",
                "Fight outside bar",
                "Chikondi Banda", "Open"));

        // ---- CASES ----
        ds.cases.add(new CaseRecord(1, "CASE-2026-001", "OB-2026-001",
                "Motorcycle Theft Investigation", "Theft", "High",
                "Under Investigation", "Jose Phiri",
                "2026-02-10", "2026-02-12"));
        ds.cases.add(new CaseRecord(2, "CASE-2026-002", "OB-2026-002",
                "Mobile Money Fraud Case", "Fraud", "Medium",
                "Open", "Chikondi Banda",
                "2026-02-11", "2026-02-11"));
        ds.cases.add(new CaseRecord(3, "CASE-2026-003", "OB-2026-003",
                "Bar Assault Investigation", "Assault", "Low",
                "Open", "Emmie Mwale",
                "2026-02-12", "2026-02-12"));

        // ---- SUSPECTS ----
        ds.suspects.add(new Suspect(1, "Peter Moyo", "P-Moyo", 28, "Male",
                "Area 18", "0988887776", "CASE-2026-001", "In Custody"));
        ds.suspects.add(new Suspect(2, "Grace Nkhoma", "G-Nkhoma", 34, "Female",
                "Central Market", "0888111222", "CASE-2026-002", "Released on Bail"));
        ds.suspects.add(new Suspect(3, "James Zulu", "J-Zulu", 22, "Male",
                "Kamuzu Road", "0977111333", "CASE-2026-003", "At Large"));

        // ---- EVIDENCE ----
        ds.evidence.add(new Evidence(1, "EVD-001", "Physical",
                "CASE-2026-001", "Recovered ignition key fragment",
                "Wanangwa Tembo", "2026-02-11", "Vault A - Shelf 2"));
        ds.evidence.add(new Evidence(2, "EVD-002", "Digital",
                "CASE-2026-002", "Screenshot of fraudulent transaction",
                "Jose Phiri", "2026-02-11", "Vault B - Shelf 1"));
        ds.evidence.add(new Evidence(3, "EVD-003", "Physical",
                "CASE-2026-003", "Broken beer bottle",
                "Emmie Mwale", "2026-02-12", "Vault A - Shelf 5"));

        return ds;
    }
}
