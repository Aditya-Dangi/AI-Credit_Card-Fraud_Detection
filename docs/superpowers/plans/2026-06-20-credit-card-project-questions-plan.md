# Credit Card Project Questions Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rebuild the simplified backend interview Word guide with 25 additional credit-card project questions covering the implemented Spring Boot backend, a clearly planned Angular frontend, and frontend-backend integration.

**Architecture:** Extend the existing data-driven `SECTIONS` structure in `build_interview_guide.py`, keeping document rendering and question numbering automatic. Add a focused structural test that imports the builder data before generating the document, then perform Word/PDF render verification after generation.

**Tech Stack:** Python 3, python-docx, unittest, Microsoft Word PDF export, pypdfium2.

---

### Task 1: Add failing structural tests

**Files:**
- Create: `test_interview_guide.py`
- Test: `test_interview_guide.py`

- [ ] **Step 1: Write the failing tests**

```python
import unittest
from build_interview_guide import SECTIONS


class InterviewGuideStructureTest(unittest.TestCase):
    def test_guide_contains_93_questions(self):
        self.assertEqual(93, sum(len(items) for _, _, items in SECTIONS))

    def test_project_section_contains_25_questions_before_dsa(self):
        titles = [title for title, _, _ in SECTIONS]
        project_index = titles.index("Credit Card Project: Backend + Angular")
        self.assertEqual(25, len(SECTIONS[project_index][2]))
        self.assertEqual("DSA Coding Essentials", titles[project_index + 1])

    def test_project_questions_cover_backend_frontend_and_integration(self):
        project = next(items for title, _, items in SECTIONS
                       if title == "Credit Card Project: Backend + Angular")
        questions = " ".join(item[0].lower() for item in project)
        for required in ("jwt", "angular", "interceptor", "cors", "duplicate"):
            self.assertIn(required, questions)
```

- [ ] **Step 2: Run tests and verify RED**

Run:

```powershell
& 'C:\Users\admin\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe' -m unittest -v test_interview_guide.py
```

Expected: failures because the current guide has 68 questions and no `Credit Card Project: Backend + Angular` section.

### Task 2: Add the project-specific question section

**Files:**
- Modify: `build_interview_guide.py`
- Test: `test_interview_guide.py`

- [ ] **Step 1: Add exactly 25 question tuples**

Insert a `Credit Card Project: Backend + Angular` section before `DSA Coding Essentials`. Each tuple must retain the existing six fields:

```python
(question, simple_answer, interview_answer, easy_example, code_or_none, remember)
```

The 25 questions must be grouped by content as 10 backend, 8 planned Angular frontend, and 7 integration questions. Answers must explicitly distinguish current implementation from proposed frontend or backend improvements.

- [ ] **Step 2: Update contents and weekly-plan text**

Add this contents entry before DSA:

```python
("6", "Credit Card Project: Backend + Angular", "Defend the real backend and planned frontend")
```

Renumber DSA to 7. Update the week-four plan to include project questions, authorization, Angular API flow, Swagger, and Flyway.

- [ ] **Step 3: Run tests and verify GREEN**

Run:

```powershell
& 'C:\Users\admin\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe' -m unittest -v test_interview_guide.py
```

Expected: 3 tests pass.

### Task 3: Generate and structurally validate the DOCX

**Files:**
- Modify: `Backend_Interview_Guide_12-15_LPA_Simplified.docx`
- Run: `build_interview_guide.py`

- [ ] **Step 1: Generate the document**

Run:

```powershell
& 'C:\Users\admin\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe' '.\build_interview_guide.py'
```

Expected output includes `Questions: 93`.

- [ ] **Step 2: Validate question sequence**

Open the DOCX with python-docx, collect `Q<number>.` markers, and assert that the unique sorted range is exactly 1 through 93 with no missing or duplicate question banners.

- [ ] **Step 3: Validate required project text**

Assert that the generated document contains `Credit Card Project: Backend + Angular`, `Current backend`, `Planned Angular frontend`, JWT, CORS, interceptor, and idempotency content.

### Task 4: Render and visually verify

**Files:**
- Read: `Backend_Interview_Guide_12-15_LPA_Simplified.docx`
- Create internally: `.codex-artifacts/guide-project-v3/guide.pdf`
- Create internally: `.codex-artifacts/guide-project-v3/page-*.png`

- [ ] **Step 1: Export through Microsoft Word**

Open the DOCX invisibly using Word COM and export it to PDF.

- [ ] **Step 2: Rasterize every page**

Use bundled `pypdfium2` at 1.5x scale to generate one PNG per PDF page.

- [ ] **Step 3: Inspect every page**

Check every page at original detail for clipped text, split question blocks, code overflow, broken tables, missing glyphs, inconsistent headers/footers, and awkward page breaks. If defects appear, revise the builder, regenerate, and repeat the full render.

- [ ] **Step 4: Run final verification**

Re-run unit tests, reopen the DOCX with python-docx, verify 93 questions, and confirm the Word page count before delivery.

No commit step is included because this workspace is not an active Git repository.
