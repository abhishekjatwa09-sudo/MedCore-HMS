"""
Smart Hospital Management System - AI-Assisted Analytics Microservice (FastAPI)
B.Tech CSE DBMS Mini-Project (2026-2027)

IMPORTANT SAFEGUARDS:
- Performs deterministic clinical text organization, extractive summarization,
  and aggregated hospital workload analytics locally without sending PII to external APIs.
- NEVER diagnoses patients or prescribes medications.
- All clinical summaries carry PENDING_REVIEW status requiring doctor approval.
"""

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from typing import List, Dict, Any, Optional
import re

app = FastAPI(
    title="Smart Hospital AI Analytics Service",
    description="Modular FastAPI microservice for AI-assisted clinical record summarization, history organization, workload insights, and smart slot suggestions.",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


class RecordSummarizeRequest(BaseModel):
    age: int = 0
    gender: str = "Unknown"
    allergies: str = "None recorded"
    visit_date: str = ""
    symptoms: str = ""
    diagnosis: str = ""
    treatment_notes: str = ""
    follow_up: str = ""


class VisitItem(BaseModel):
    visit_date: str = ""
    doctor: str = ""
    symptoms: str = ""
    diagnosis: str = ""
    treatment: str = ""


class HistorySummarizeRequest(BaseModel):
    age: int = 0
    gender: str = "Unknown"
    blood_group: str = "Not recorded"
    allergies: str = "None recorded"
    medical_history: str = "None recorded"
    visits: List[VisitItem] = Field(default_factory=list)


class HospitalInsightsRequest(BaseModel):
    totalPatients: int = 0
    totalDoctors: int = 0
    totalDepartments: int = 0
    totalAppointments: int = 0
    completedAppointments: int = 0
    pendingAppointments: int = 0
    totalRevenue: float = 0.0
    pendingPayments: float = 0.0
    departmentWorkload: Dict[str, int] = Field(default_factory=dict)


class SlotSuggestRequest(BaseModel):
    doctor_name: str
    department: str
    date: str
    open_slots: List[str] = Field(default_factory=list)


def clean_text(val: Optional[str], fallback: str = "Not recorded") -> str:
    if not val or not val.strip():
        return fallback
    return re.sub(r"\s+", " ", val.strip())


@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "service": "smart-hospital-ai-service",
        "disclaimer": "AI-assisted analytics only. Does not diagnose or prescribe.",
    }


@app.post("/api/ai/summarize-record")
def summarize_medical_record(req: RecordSummarizeRequest):
    symptoms = clean_text(req.symptoms)
    diagnosis = clean_text(req.diagnosis)
    treatment = clean_text(req.treatment_notes)
    follow_up = clean_text(req.follow_up, "None specified")
    allergies = clean_text(req.allergies, "None recorded")

    summary = (
        f"[Doctor Review Required] Clinical summary for {req.age}-year-old {req.gender.lower()} "
        f"patient (Visit: {req.visit_date}). Presenting symptoms recorded: {symptoms}. "
        f"Doctor-entered diagnosis: {diagnosis}. Documented treatment notes: {treatment}. "
        f"Recommended follow-up: {follow_up}."
    )

    highlights = [
        f"• Recorded Diagnosis: {diagnosis}",
        f"• Primary Symptoms: {symptoms[:120]}{'...' if len(symptoms) > 120 else ''}",
        f"• Allergy Alert: {allergies}",
        f"• Follow-up Plan: {follow_up}",
    ]

    return {
        "summary": summary,
        "highlights": "\n".join(highlights),
        "requires_doctor_approval": True,
        "disclaimer": "Summary reflects only recorded clinical notes; no new medical facts inferred.",
    }


@app.post("/api/ai/summarize-history")
def summarize_patient_history(req: HistorySummarizeRequest):
    allergies = clean_text(req.allergies, "None recorded")
    baseline = clean_text(req.medical_history, "None recorded")
    blood_group = clean_text(req.blood_group, "Not recorded")

    if not req.visits:
        visit_digest = "No previous outpatient medical records found in DBMS."
    else:
        entries = []
        for v in req.visits:
            entries.append(f"{v.visit_date} ({v.doctor}): {clean_text(v.diagnosis)}")
        visit_digest = " -> ".join(entries)

    summary = (
        f"Structured Patient History Digest for {req.age}-year-old {req.gender.lower()} "
        f"(Blood Group: {blood_group}). Recorded Chronic Conditions/History: {baseline}. "
        f"Recorded Allergies: {allergies}. Chronological Visit Timeline ({len(req.visits)} visits): {visit_digest}."
    )

    highlights = [
        f"• Recorded Allergies: {allergies}",
        f"• Chronic Conditions / Baseline: {baseline}",
        f"• Blood Group: {blood_group}",
        f"• Total Clinical Visits Reviewed: {len(req.visits)}",
    ]

    return {
        "summary": summary,
        "highlights": "\n".join(highlights),
        "requires_doctor_approval": True,
        "disclaimer": "Strictly organized from existing DBMS records; missing fields are never invented.",
    }


@app.post("/api/ai/hospital-insights")
def analyze_hospital_insights(req: HospitalInsightsRequest):
    completion_rate = (
        round((req.completedAppointments / req.totalAppointments) * 100, 1)
        if req.totalAppointments > 0
        else 0.0
    )
    collection_total = req.totalRevenue + req.pendingPayments
    collection_rate = (
        round((req.totalRevenue / collection_total) * 100, 1)
        if collection_total > 0
        else 100.0
    )

    overview = (
        f"Smart Hospital Analytics Engine evaluated {req.totalPatients} patients, "
        f"{req.totalDoctors} doctors across {req.totalDepartments} departments, and "
        f"{req.totalAppointments} total appointments. Appointment completion rate is {completion_rate}% "
        f"and billing collection efficiency is {collection_rate}%."
    )

    trends = [
        f"Completion Ratio: {req.completedAppointments}/{req.totalAppointments} appointments completed ({completion_rate}%).",
        f"Queue Load: {req.pendingAppointments} appointment(s) currently pending review/consultation.",
        f"Financial Health: Rs. {req.totalRevenue:,.2f} collected vs Rs. {req.pendingPayments:,.2f} outstanding.",
    ]

    dept_insights: List[str] = []
    if req.departmentWorkload:
        sorted_depts = sorted(req.departmentWorkload.items(), key=lambda x: x[1], reverse=True)
        top_dept, top_count = sorted_depts[0]
        dept_insights.append(f"Peak Workload Department: {top_dept} with {top_count} scheduled visit(s).")
        for dept_name, count in sorted_depts:
            share = round((count / max(req.totalAppointments, 1)) * 100, 1)
            dept_insights.append(f"{dept_name}: {count} appointment(s) ({share}% of total volume).")
    else:
        dept_insights.append("Insufficient department appointment data to rank workload.")

    recommendations: List[str] = []
    if req.pendingPayments > 0:
        recommendations.append(
            f"Initiate automated pending-payment reminders for Rs. {req.pendingPayments:,.2f} unpaid balance."
        )
    if req.pendingAppointments > 0:
        recommendations.append(
            f"Prioritize front-desk confirmation for {req.pendingAppointments} pending appointment(s)."
        )
    if req.departmentWorkload:
        top_dept = max(req.departmentWorkload.items(), key=lambda x: x[1])[0]
        recommendations.append(
            f"Consider adding extra consultation slots in {top_dept} during peak weekday hours."
        )
    if not recommendations:
        recommendations.append("Operations are balanced across all departments with no pending bottlenecks.")

    return {
        "overview": overview,
        "trends": trends,
        "departmentWorkloadInsights": dept_insights,
        "managementRecommendations": recommendations,
    }


@app.post("/api/ai/suggest-slots")
def suggest_slots(req: SlotSuggestRequest):
    if not req.open_slots:
        return {
            "recommended_slots": [],
            "reasoning": f"No open slots are available for {req.doctor_name} ({req.department}) on {req.date}. Please select another date.",
        }

    # Prioritize morning and early afternoon slots if available
    preferred = req.open_slots[:4]
    return {
        "recommended_slots": preferred,
        "reasoning": (
            f"AI Slot Assistant identified {len(preferred)} optimal non-conflicting slots for "
            f"{req.doctor_name} ({req.department}) on {req.date}: {', '.join(preferred)}. "
            f"All bookings remain strictly validated by Spring Boot DBMS conflict checks."
        ),
    }
