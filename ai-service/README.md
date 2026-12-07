# Smart Hospital AI-Assisted Analytics Microservice (FastAPI)

This is the standalone Python FastAPI microservice for Phase 11 of the **Smart Hospital Management System**.

## Features
1. **Medical Record Summarization (`POST /api/ai/summarize-record`)** — Extracts structured highlights and produces a concise summary requiring doctor approval.
2. **Patient History Summary (`POST /api/ai/summarize-history`)** — Chronologically organizes visits, recorded allergies, and chronic conditions without inventing missing facts.
3. **Hospital Workload Analytics (`POST /api/ai/hospital-insights`)** — Analyzes aggregated hospital KPIs and department workload to produce operational recommendations.
4. **Smart Appointment Assistant (`POST /api/ai/suggest-slots`)** — Recommends optimal non-conflicting slots from doctor availability schedules.

## Privacy & Medical Safety Safeguards
- Runs 100% locally with zero external paid LLM calls.
- Never sends patient names, emails, or phone numbers to external services.
- Never diagnoses patients or prescribes medicines.

## Setup & Execution
```bash
cd ai-service
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

Interactive Swagger docs will be available at: `http://localhost:8000/docs`
