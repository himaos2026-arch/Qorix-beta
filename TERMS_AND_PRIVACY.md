# QORIX — MASTER TERMS AND CONDITIONS, ACCEPTABLE USE POLICY & PRIVACY POLICY

**Document Version:** 3.0 (Comprehensive Launch Edition)
**Effective Date:** December 24, 2026
**Last Updated:** December 24, 2026
**Platform / Application Name:** QORIX by TESLOK EDUTECH AI
**Developer & Studio:** Athokpam Labs · Founder: Bishanta Athokpam
**Android Application ID:** `com.aistudio.deepfind.kqvxzm`
**Principal Jurisdiction:** Imphal, Manipur, India

---

## PREAMBLE AND IMPORTANT NOTICE TO USERS

PLEASE READ THIS MASTER AGREEMENT CAREFULLY BEFORE CREATING AN ACCOUNT, GRANTING DEVICE PERMISSIONS, CONNECTING EXTERNAL SERVERS, UPLOADING PHOTOS OR DOCUMENTS, OR USING ANY FEATURE OF QORIX. THIS DOCUMENT CONSTITUTES A LEGALLY BINDING AGREEMENT BETWEEN YOU AND TESLOK EDUTECH AI / ATHOKPAM LABS GOVERNING YOUR ACCESS TO AND USE OF THE QORIX ANDROID APPLICATION, THE QORIX WEB WORKSPACE AND COMPANION INTERFACE, THE QORIX FULL-STACK BACKEND SERVER, THE POWER-BUTTON DIGITAL ASSISTANT OVERLAY, THE LIVE EXECUTIVE BOARDROOM CALL ENVIRONMENT, THE QORIX IMAGE STUDIO, AND THE MODEL CONTEXT PROTOCOL (MCP) CLIENT.

BY AUTHENTICATING VIA GOOGLE SIGN-IN OR EMAIL AND PASSWORD, COMPLETING THE MANDATORY FIVE-STEP POST-LOGIN CALIBRATION AND PERMISSIONS GATE, CHECKING THE ELECTRONIC ACCEPTANCE BOX, OR CONTINUING TO OPERATE ANY MODULE OF THE SERVICE, YOU EXPRESSLY ACKNOWLEDGE THAT YOU HAVE READ, UNDERSTOOD, AND AGREED TO BE LEGALLY BOUND BY EVERY PROVISION OF THESE TERMS AND CONDITIONS, THE ACCEPTABLE USE POLICY, THE PRIVACY POLICY, AND SCHEDULES A THROUGH E ATTACHED HERETO. IF YOU DO NOT AGREE WITH ANY PROVISION OF THIS AGREEMENT, YOU MUST NOT CHECK THE ACCEPTANCE BOX, MUST NOT ACCESS THE WORKSPACE, AND MUST IMMEDIATELY CEASE USE OF AND UNINSTALL THE APPLICATION FROM YOUR DEVICE.

---

## 1. ACCEPTANCE OF TERMS, SCOPE, LEGAL CAPACITY & MINORS

### 1.1 Binding Electronic Contract
This Master Agreement ("Agreement" or "Terms") forms a binding electronic contract within the meaning of the Information Technology Act, 2000 (India), the Indian Contract Act, 1872, the Electronic Signatures in Global and National Commerce Act (E-SIGN Act), and equivalent electronic commerce statutes worldwide. Because QORIX enforces a mandatory, non-skippable post-login calibration, permissions verification, and Terms acceptance gate prior to granting access to the Companion Workspace, Control Center, Playbook, or Specialist Agents, your affirmative checkbox selection and tap of "Accept & Launch QORIX" constitutes your electronic signature and unequivocal assent to this Agreement.

### 1.2 Scope of Covered Services
These Terms apply uniformly across every client, interface, and distribution channel through which QORIX is made available by TESLOK EDUTECH AI and Athokpam Labs ("Developer," "we," "us," or "our"), including without limitation:
(a) The native QORIX Android application (`com.aistudio.deepfind.kqvxzm`) distributed via Google Play Store, direct APK packages, internal testing tracks, or developer builds;
(b) The QORIX Companion Web Workspace, Interactive Preview, and Control Center served locally or over HTTPS;
(c) The QORIX Node.js / Express companion backend server and REST API endpoints when self-hosted or hosted by TESLOK EDUTECH AI;
(d) The Android Default Digital Assistant and Power-Button Voice Interaction overlay (`DeepfindVoiceInteractionService` and `DeepfindAssistantActivity`);
(e) All nine (9) Specialist Agents (#1 CEO Agent through #9 Personal Assistant), Thinker Mode reasoning workflows, Live Web Search retrieval, Multimodal Photo Vision, PDF document analysis and export, QORIX Image Studio, Live Executive Board Call, Living Memory, Workspace App Actions, and the Model Context Protocol (MCP) JSON-RPC 2.0 client; and
(f) All associated documentation, release notes, launch playbooks, updates, patches, and visual assets.

### 1.3 Individual, Organizational, and Institutional Authority
If you register for, deploy, or operate QORIX on behalf of a company, startup, partnership, school, coaching institute, university, government body, or other legal entity ("Organization"), you represent and warrant that: (i) you possess full legal authority to bind that Organization to this Agreement; (ii) you have reviewed and approved any applicable internal IT, data-governance, and academic policies prior to connecting organizational accounts or MCP servers; and (iii) all references to "you" and "your" in this Agreement shall apply jointly and severally to you as an individual user and to the Organization.

### 1.4 Minimum Age, Minors, and Verifiable Parental or Guardian Consent
Access to QORIX is subject to strict age and legal-capacity requirements:
(a) **General Minimum Age:** You must be at least thirteen (13) years of age (or sixteen (16) years of age where required by applicable regional data protection legislation, including Member States of the European Economic Area and the United Kingdom) to operate an account on QORIX.
(b) **Contractual Capacity in India:** Under Section 11 of the Indian Contract Act, 1872 and Section 9 of India's Digital Personal Data Protection Act, 2023 ("DPDP Act"), an individual under eighteen (18) years of age is a minor / child for legal contracting and personal data processing purposes. Where a user under eighteen (18) years of age uses QORIX—including for academic preparation, competitive exam coaching (such as JEE, NEET, UPSC, or board examinations via the #5 Exam Agent), coding education, or creative study—a parent, lawful guardian, or authorized educational institution must review this Agreement, grant verifiable consent on the minor's behalf, and supervise the minor's interactions, microphone usage, uploaded files, and external integrations.
(c) **Child Safety Commitment:** In compliance with the DPDP Act, 2023, QORIX does not knowingly engage in behavioral tracking, targeted advertising, or detrimental profiling directed at children. If we learn that personal data of a child below the applicable statutory age has been collected without required parental or guardian consent, we will take prompt steps to suspend the account and erase such data upon verified request.

### 1.5 Supplemental Terms and Precedence
Certain features—such as self-hosted backend deployments, third-party MCP servers, third-party cloud AI APIs, or institutional pilot programs—may display supplemental disclosures or require separate credentials. In the event of an express conflict between a supplemental written agreement executed by TESLOK EDUTECH AI and this Master Agreement, the supplemental agreement shall govern solely with respect to the specific feature or deployment covered therein.

---

## 2. COMPREHENSIVE DEFINITIONS AND CORE PLATFORM ARCHITECTURE

For precision and consistency throughout this Agreement, the following capitalized terms shall carry the meanings assigned below:

2.1 **"Account"** means your unique authenticated user identity established via Google Sign-In (Android Credential Manager / OAuth 2.0) or Firebase Email and Password authentication, cryptographically scoped to a distinct Firebase User Identifier ("UID").

2.2 **"Specialist Agents"** means the nine (9) domain-specialized AI personas orchestrated inside QORIX, each maintaining distinct system instructions, routing heuristics, visual mascot identity, and speech synthesis calibration: #1 CEO Agent, #2 Research Agent, #3 Math Agent, #4 Coding Agent, #5 Exam Agent, #6 Analyst Agent, #7 Creative Agent, #8 Security Agent, and #9 Personal Assistant.

2.3 **"Companion Workspace"** means the primary multi-agent conversational interface, chat history ledger, thinking-trace drawer, live code preview canvas, multimodal attachment uploader, and action-card handoff environment synchronized to your local storage and/or per-UID Cloud Firestore namespace.

2.4 **"Thinker Mode"** means the user-selectable extended reasoning configuration that allocates deeper multi-step analytical deliberation and expanded output token budgets prior to producing a final response, displaying a collapsible thinking summary ("Thought for Xs") upon completion.

2.5 **"Live Web Search"** means the user-toggleable real-time web retrieval pipeline (powered by external search APIs such as Tavily Search) that fetches current public web snippets and source metadata to ground time-sensitive or research-intensive prompts.

2.6 **"Multimodal Processing"** means the ingestion, encoding, and analysis of user-uploaded non-text files—including photographic images (JPEG, PNG, WebP) and Portable Document Format (`.pdf`) documents up to the platform size threshold—via vision-capable generative AI models.

2.7 **"QORIX Image Studio"** means the integrated visual generation and customization module allowing users to specify a topic, artistic style (Photorealistic, Cinematic, 3D Art, Anime, Logo), aspect ratio (`1:1`, `9:16`, `16:9`), and optional reference photograph to synthesize or transform images through configured image-generation models.

2.8 **"Live Executive Board Call"** means the interactive multi-agent voice and text conference room in which all nine (9) Specialist Agents convene simultaneously, conduct a sequential roll-call greeting, accept a spoken or typed user agenda, deliberate in alternating spoken turns, and archive a meeting transcript summary to Chat History.

2.9 **"Power-Button Digital Assistant"** means the optional Android operating system integration implemented via `DeepfindVoiceInteractionService` and `DeepfindAssistantActivity`, enabling users who manually designate QORIX as their Default Digital Assistant in Android Settings to summon a translucent QORIX overlay by long-pressing the hardware power button or invoking the system assist gesture.

2.10 **"Control Center"** means the unified workspace governance screen (accessible from the Control tab) through which users manage Intelligence Engine modes (Balanced, Thinker, Fast), toggle Live Web Search and Voice Replies, launch Image Studio or Live Board Call, inspect mandatory permission status, export chat history as JSON, clear conversations, configure Agent #9 Voice Styles, manage MCP servers, or trigger Sign Out & Reset Permissions.

2.11 **"Model Context Protocol (MCP) Server"** means any external, cloud-hosted, or locally hosted JSON-RPC 2.0 server implementing the Model Context Protocol (Streamable HTTP / Server-Sent Events, protocol version `2024-11-05`) that you voluntarily configure in QORIX by supplying an endpoint URL and optional authentication credentials.

2.12 **"Workspace App Actions"** means zero-configuration operating system intents, deep links, and web compose URLs prepared by QORIX (`WorkspaceActionRouter` on Android or web action cards in the companion workspace) for user-confirmed handoff to external applications such as Gmail, WhatsApp, Slack, SMS, Calendar, or Phone Dialer.

2.13 **"Living Memory"** means the persistent, user-inspectable contextual preference and project memory system stored inside your isolated per-UID namespace so Specialist Agents can maintain continuity across sessions.

2.14 **"Emergency AI Halt"** means the immediate user-controlled safety switch inside Settings / Security controls that suspends all outbound generative AI inference calls from your device until explicitly re-enabled by you.

2.15 **"User Content"** means all text prompts, voice recordings and transcriptions, uploaded images, reference photographs, PDF files, calibration answers, Living Memory notes, boardroom agendas, MCP server configurations, and chat exports that you submit, upload, or store within QORIX.

2.16 **"Output"** means all text responses, reasoning traces, tables, structured study plans, source code, HTML/SVG live previews, exported PDF documents, synthesized speech audio, and generated or edited images produced by QORIX in response to your User Content.

2.17 **"Sub-Processor" or "External Provider"** means any third-party cloud infrastructure, authentication, database, search, or generative AI model provider utilized to operate QORIX, including without limitation Google Firebase, Google Cloud / Vertex AI (Gemini & Imagen), Groq, Tavily, and any image-generation or MCP endpoint configured for inference.

---

## 3. ACCOUNT REGISTRATION, REAL AUTHENTICATION & SECURITY OBLIGATIONS

### 3.1 Supported Authentication Methods
Access to the QORIX workspace requires authenticated sign-in. QORIX supports:
(a) **Google Sign-In:** Federated authentication using Android Credential Manager and Google OAuth 2.0 identity tokens verified by Firebase Authentication; and
(b) **Email and Password Authentication:** Direct account creation, sign-in, and password recovery via Firebase Authentication email verification and password-reset workflows.

You agree to provide truthful, accurate, and complete registration details—including your real name during post-login calibration—and to keep your contact details current so critical security or legal notices can reach you.

### 3.2 Per-UID Cryptographic Isolation
Every authenticated QORIX Account is strictly partitioned by its Firebase UID. Cloud Firestore security rules are architected to deny cross-tenant reads and writes across all user-scoped collections, including `companionMessages`, `tasks`, `meetings`, `researchProjects`, `examReports`, `memories`, and `auditLogs`. You must never attempt to query, enumerate, guess, or access any document path, session identifier, or storage bucket belonging to another UID.

### 3.3 Credential Custody and Device Security
You bear sole responsibility for safeguarding:
(a) Your Google account credentials, multi-factor authentication (MFA) devices, and QORIX email password;
(b) Your Android smartphone, tablet, or desktop workstation lock screen, biometric unlock settings, and browser profile;
(c) Any third-party MCP Bearer tokens, database connection strings, webhook secrets, or personal API keys you store locally on your device or in self-hosted `.env` files; and
(d) All activity, prompts, API consumption, and third-party handoffs initiated under your authenticated session.

### 3.4 Security Audit Logging
To promote accountability and user oversight, QORIX records material workspace events—such as specialist routing, MCP handshake syncs, calibration completion, permission state updates, and Emergency AI Halt toggles—in a local and/or per-UID audit log. You acknowledge that such diagnostic logs are essential for troubleshooting, security review, and abuse prevention.

### 3.5 Self-Hosted Backend & Developer API Key Security
If you download and deploy the QORIX Full-Stack Launch Package (including the Node.js `backend/server.js`, Android Studio project, or companion HTML client) for personal testing or commercial redistribution:
(a) You are solely responsible for securing, rotating, and restricting all third-party API keys (Gemini, Groq, Tavily, Hugging Face, Together, Firebase, or custom endpoints);
(b) Before publishing any public build to the Google Play Store or hosting a public web domain, you MUST route all AI and search requests through a secured server-side backend proxy protected by authentication, Firebase App Check, and per-user rate limiting rather than embedding live secret keys in client-side source code; and
(c) TESLOK EDUTECH AI bears zero liability for quota exhaustion, unexpected third-party billing charges, or credential compromise resulting from improperly exposed API keys in self-hosted or modified builds.

### 3.6 Account Suspension, Restriction, and Voluntary Termination
You may sign out at any time from the Control Center ("Sign Out & Reset Permissions"), clear your local and cloud conversation threads, or request permanent account deletion. We reserve the right to temporarily suspend, rate-limit, or permanently terminate access to cloud-hosted QORIX services without prior notice if we reasonably determine that an Account: (i) violates this Agreement or the Acceptable Use Policy; (ii) attempts to bypass Firebase App Check, authentication gates, or mandatory permission checks; (iii) launches automated scraping, denial-of-service, or quota-draining attacks; or (iv) creates legal, financial, or security risk for TESLOK EDUTECH AI or other users.

---

## 4. MANDATORY POST-LOGIN CALIBRATION, RUNTIME PERMISSIONS & LAUNCH GATE

### 4.1 Non-Skippable Five-Step Onboarding & Permissions Gate
To ensure informed consent, proper personalization, and transparent hardware access, QORIX enforces a mandatory five-step calibration and compliance gate immediately following initial sign-in (and after any permission reset):
- **Step 1 — Identity & Role Calibration:** Entry of your full name (minimum two characters) and primary professional or academic role so all nine Specialist Agents tailor their communication register.
- **Step 2 — Workspace Tools & MCP Stack Selection:** Choice of active productivity workflows (such as Gmail, Slack MCP, GitHub MCP, WhatsApp & SMS, Calendar, Notion MCP, and Boardroom).
- **Step 3 — Agent #9 Voice Style Selection:** Selection and optional live speech audition of your preferred Assistant voice profile (Warm Executive, Crisp Briefing, Calm Companion, Energetic Coach, or Deep Studio).
- **Step 4 — Mandatory Runtime Permissions Gate:** Explicit review and grant of required system capabilities—Microphone & Live Voice (`RECORD_AUDIO`), Photos, Camera & PDF Storage (`READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE`), and Notifications & Default Assistant Alerts (`POST_NOTIFICATIONS`)—required to deliver QORIX's full multimodal and voice control suite.
- **Step 5 — Master Terms & Privacy Policy Acceptance:** Full in-app review and affirmative checkbox acceptance of this Master Agreement (Version 3.0).

This five-step gate cannot be skipped. Navigation to the Companion Workspace, Control Center, or Playbook remains locked until authentication, required permissions, and Terms acceptance are all verified.

### 4.2 Operating System Permission Controls & Revocation
On Android and modern web browsers, hardware permissions are ultimately governed by your operating system or browser permission manager. You may revoke Microphone, Media/Photos, or Notification permissions at any time via Android System Settings or browser site settings, or reset your QORIX gate state via Control Center → "Sign Out & Reset Permissions." You acknowledge that revoking mandatory permissions will disable dependent voice, vision, PDF, or notification features and may trigger re-verification upon your next sign-in.

### 4.3 Default Digital Assistant Opt-In
Designating QORIX as your Android Default Digital Assistant (`Settings → Apps → Default apps → Digital assistant app → QORIX`) is a system-level user action controlled exclusively by Android OS. QORIX cannot silently override your device's default assistant without your explicit manual confirmation in Android Settings.

---

## 5. ARTIFICIAL INTELLIGENCE MODELS, MULTI-PROVIDER ROUTING & OUTPUT LIMITATIONS

### 5.1 Multi-Model Cloud Orchestration
QORIX dynamically routes prompts across cloud-hosted generative AI and search providers to balance reasoning depth, multimodal capability, and latency. Depending on your selected mode (Balanced, Thinker Mode, or Fast), attachment type, and regional availability, your request may be processed by:
(a) **Google Gemini / Vertex AI Models** (e.g., Gemini 2.5 Flash and successors) for multimodal photo/PDF vision, complex synthesis, and structured tool reasoning;
(b) **Groq High-Speed Inference Models** (e.g., Llama 3.3 70B Versatile, Llama 4 Scout, Qwen 3, or active open-weight models discovered dynamically via the Groq API) for low-latency text generation and failover;
(c) **Tavily Web Search API** when Live Web Search is enabled to retrieve live web snippets and URLs; and
(d) **Image Synthesis Providers** (e.g., Google Imagen 4 Ultra / Imagen 4 / Imagen 3, Gemini native image editing, Together/Hugging Face FLUX, or fallback FLUX rendering endpoints) when you invoke QORIX Image Studio.

### 5.2 Probabilistic Nature of Generative AI ("Hallucinations")
You expressly understand and agree that large language models, vision-language models, and diffusion image generators operate probabilistically rather than deterministically. Accordingly, Outputs may occasionally:
(a) Contain factual inaccuracies, fabricated citations, outdated statistics, or misattributed quotations ("hallucinations");
(b) Misread blurry, handwritten, low-contrast, or complex multi-column tables in uploaded images or PDFs;
(c) Produce software code with logical defects, deprecated library calls, or security vulnerabilities;
(d) Generate visual artifacts, distorted text, or geographically imprecise renderings in synthesized maps, diagrams, or illustrations; or
(e) Differ across repeated runs of the exact same prompt.

### 5.3 No Professional, Legal, Medical, Financial, or Certified Advice
QORIX IS A GENERAL-PURPOSE AI PRODUCTIVITY, EDUCATIONAL, AND DRAFTING ASSISTANT. NEITHER QORIX NOR ANY OF ITS NINE SPECIALIST AGENTS PROVIDES:
- **Legal Advice:** Nothing generated by QORIX constitutes formal legal advice, representation, or an attorney-client relationship. Always consult a qualified advocate or licensed attorney before executing contracts, filing legal claims, or relying on statutory interpretations.
- **Medical or Healthcare Advice:** QORIX does not diagnose, treat, cure, or prevent any physical or mental health condition. Never disregard professional medical advice or delay seeking urgent care because of an AI response.
- **Financial, Tax, or Investment Advice:** Outputs from #6 Analyst Agent or any other specialist regarding budgets, valuations, taxes, securities, or business strategy are informational estimates only and do not constitute regulated advice from a Chartered Accountant (CA), SEBI-registered advisor, CPA, or broker-dealer.
- **Engineering, Safety, or Compliance Certification:** Outputs from #4 Coding Agent or #8 Security Agent do not substitute for professional code audits, certified penetration testing, structural engineering review, or regulatory compliance sign-off.

### 5.4 Mandatory Human Oversight
You agree to exercise independent human judgment and verify every critical fact, calculation, date, legal clause, financial number, code snippet, and generated image before relying upon it, publishing it, transmitting it to third parties, or deploying it in a production or safety-sensitive environment.

---

## 6. MULTIMODAL PROCESSING: PHOTO VISION, PDF UPLOADS & PDF EXPORT

### 6.1 Supported File Uploads and Size Limits
QORIX allows you to attach images (`image/*`) and Portable Document Format files (`.pdf`, `application/pdf`) up to twelve megabytes (12 MB) per file directly from the Companion Workspace `+` attachment control. Attached files are encoded (e.g., base64 inline data) and transmitted over encrypted TLS/HTTPS to vision-capable AI endpoints strictly to fulfill your prompt.

### 6.2 User Warranties for Uploaded Files
By uploading any photo, screenshot, scanned page, or PDF document to QORIX, you represent and warrant that:
(a) You own all necessary rights, licenses, and permissions to upload and process the file;
(b) The file does not contain malware, exploit payloads, illegal contraband, child sexual abuse material (CSAM), or non-consensual intimate imagery;
(c) You have obtained any legally required consent from identifiable individuals appearing in photographs or named in private records before uploading them; and
(d) You will avoid uploading highly sensitive government credentials (such as Aadhaar numbers, PAN cards, passport numbers, banking PINs, or unredacted medical charts) unless strictly necessary and acceptable under your own risk tolerance and the privacy terms of our cloud sub-processors.

### 6.3 Automated PDF Export Feature
QORIX provides a one-tap **PDF** export control in every assistant reply toolbar as well as automatic "Save PDF" cards when you request a printable document. PDF export formats the selected AI response into a clean, print-ready document via your browser or system print/PDF engine. You are solely responsible for reviewing exported PDFs for accuracy, formatting, attribution, and confidentiality prior to printing, submitting, or distributing them to third parties.

---

## 7. QORIX IMAGE STUDIO, REFERENCE PHOTO CUSTOMIZATION & VISUAL CONTENT RIGHTS

### 7.1 Prompt-Driven Image Generation
When you invoke QORIX Image Studio, QORIX collects your requested topic, visual style, and aspect ratio and submits your exact prompt to configured image-generation models. QORIX does not guarantee that every prompt will pass upstream safety filters; third-party image providers enforce automated content moderation and may refuse prompts involving violence, sexually explicit content, hate speech, political disinformation, or protected trademarks.

### 7.2 Reference Photo Upload & Photo-to-Image Customization
QORIX Image Studio allows you to upload a reference photograph to guide style, composition, or subject customization. By uploading a reference photo, you strictly warrant that:
(a) The photograph depicts you personally, or you hold explicit, documented consent from every identifiable person depicted in the photograph;
(b) You will NOT upload photographs of public figures, celebrities, minors without parental consent, or non-consenting third parties to create deceptive impersonations, defamatory imagery, forged identity documents, or non-consensual intimate deepfakes; and
(c) You accept full legal responsibility for any personality-rights, publicity-rights, privacy, or defamation claims arising from your customized images.

### 7.3 Watermarks, Cropping, and Provenance Disclosures
QORIX strives to deliver clean, presentation-ready visual outputs across supported providers. However, certain upstream providers may embed invisible cryptographic provenance signals (such as Google SynthID or C2PA Content Credentials) or apply provider-level usage terms. You agree not to misrepresent AI-generated photographs, maps, charts, or portraits as authentic documentary photographs, official government cartography, or certified legal evidence.

### 7.4 Intellectual Property and Commercial Use of Generated Images
Copyright eligibility for purely AI-generated imagery varies significantly across jurisdictions (including India, the United States, and the European Union). TESLOK EDUTECH AI makes no warranty that images generated through QORIX Image Studio are eligible for copyright registration, free of incidental similarity to third-party trademarks or artworks, or cleared for unrestricted commercial merchandising. You are responsible for conducting trademark and IP clearance before using generated logos or artwork commercially.

---

## 8. LIVE EXECUTIVE BOARD CALL, MICROPHONE PROCESSING & VOICE SYNTHESIS

### 8.1 Multi-Agent Spoken Conference Room
The Live Executive Board Call convenes all nine (9) Specialist Agents in an interactive voice-and-text room. Upon entering, the specialists perform a brief introductory roll call, after which #1 CEO Agent invites your meeting topic via microphone dictation, typed input, or quick-start chips, and orchestrates live spoken turns across the boardroom.

### 8.2 Strict User-Initiated Microphone Policy
QORIX accesses your device microphone (`RECORD_AUDIO` on Android or `SpeechRecognition` / `getUserMedia` in web browsers) ONLY when you explicitly tap a microphone control, launch Live Board Call voice capture, or invoke the Power-Button Digital Assistant. QORIX NEVER performs covert background audio surveillance, silent always-on eavesdropping, or unauthorized audio recording when the microphone control is inactive.

### 8.3 Speech Recognition and Text-to-Speech Engines
Live voice dictation relies on your device's native SpeechRecognizer service (configured for `en-IN` and supported system locales) or browser Web Speech API, while spoken replies rely on your device's Text-to-Speech (`speechSynthesis` / Android `TextToSpeech`) engine with Agent #9 pitch and speech-rate calibration. Audio transcription accuracy and voice timbre availability depend on your hardware microphone, ambient noise, and installed OS voice packs.

### 8.4 Boardroom Transcript Archival
When you conclude a Live Executive Board Call, QORIX automatically compiles a structured meeting summary and saves it to your Chat History so you can review decisions, export to PDF or JSON, or continue the discussion in Companion Chat. You may delete saved boardroom transcripts at any time from Chat History or the Control Center.

---

## 9. FULL-STACK CODE GENERATION, LIVE PREVIEW & DEVELOPER RESPONSIBILITIES

### 9.1 Sandboxed Live HTML/SVG Code Preview
When #4 Coding Agent or any specialist generates HTML or SVG code blocks, QORIX automatically renders a live visual preview inside a sandboxed `<iframe>` (`sandbox="allow-scripts"`) alongside a **Preview / Code** toggle, **Copy**, and **Expand** fullscreen viewer. While sandbox isolation restricts access to parent workspace cookies and storage, you must never enter real passwords, banking credentials, or private tokens into any AI-generated interactive form rendered inside a preview frame.

### 9.2 Production Deployment & Security Auditing
All source code, SQL queries, shell scripts, Kotlin/Compose modules, Node.js servers, Dockerfiles, and CI/CD pipelines generated by QORIX are provided as drafting aids. Before executing scripts on production servers or shipping generated code to end users, you are solely responsible for:
(a) Performing thorough code review, unit/integration testing, and static/dynamic security analysis (SAST/DAST);
(b) Checking for SQL injection, XSS, CSRF, insecure deserialization, hardcoded secrets, and broken access controls;
(c) Verifying compatibility with third-party open-source licenses (MIT, Apache 2.0, GPL, AGPL, etc.); and
(d) Ensuring compliance with platform store policies (Google Play Developer Program Policies, Apple App Store Review Guidelines, etc.).

---

## 10. ACADEMIC INTEGRITY, EXAMINATION PREPARATION & EDUCATIONAL USE (#5 EXAM AGENT)

### 10.1 Educational Study Aid Only
TESLOK EDUTECH AI builds QORIX with a strong commitment to accessible education, including structured study schedules, concept explanations, previous-year question (PYQ) practice, and rubric-style answer feedback via #5 Exam Agent for board examinations, JEE, NEET, UPSC, university coursework, and self-paced learning.

### 10.2 Anti-Cheating and Institutional Policy Compliance
You expressly agree that you will NOT use QORIX, the Power-Button Digital Assistant overlay, Photo Vision, or any Specialist Agent to:
(a) Cheat during proctored, timed, or closed-book school, board, university, or competitive examinations;
(b) Submit unattributed AI-generated essays, assignments, theses, or code where prohibited by your school, college, or examination authority; or
(c) Circumvent academic honor codes or plagiarism detection systems.

### 10.3 No Guarantee of Examination Outcomes
Practice questions, predicted weightages, and marking-scheme evaluations produced by #5 Exam Agent are illustrative educational aids only. TESLOK EDUTECH AI is not affiliated with CBSE, NTA, UPSC, ICSE, or any state examination board and makes no guarantee regarding official syllabus changes, answer keys, cutoff scores, or examination rankings.

---

## 11. MODEL CONTEXT PROTOCOL (MCP) SERVERS & THIRD-PARTY INTEGRATIONS

### 11.1 Standards-Compliant Client Architecture
QORIX implements a Model Context Protocol (MCP) JSON-RPC 2.0 client over Streamable HTTP and Server-Sent Events (SSE), targeting protocol version `2024-11-05`. Supported handshake and invocation flows include `initialize`, `tools/list`, and `tools/call`.

### 11.2 User-Supplied Endpoints and Zero Endorsement
TESLOK EDUTECH AI does not host, control, audit, or endorse any third-party or self-hosted MCP server (such as Slack MCP, Gmail & Workspace MCP, GitHub MCP, Notion MCP, PostgreSQL / Database MCP, or Custom HTTPS endpoints) that you configure inside the Control Center. Every endpoint URL and optional Authorization header / Bearer token is entered solely at your discretion.

### 11.3 Security, TLS, and Least-Privilege Obligations
When configuring MCP servers in QORIX, you agree to:
(a) Connect exclusively over encrypted HTTPS (`https://`) endpoints for any non-local traffic;
(b) Issue narrowly scoped, least-privilege tokens (such as read-only database roles or single-repository GitHub tokens) rather than root or organization-admin keys;
(c) Promptly disable or remove unused MCP servers and rotate compromised tokens; and
(d) Accept full legal and operational responsibility for any data transmitted to, retrieved from, modified in, or deleted from an external MCP server triggered by your workspace actions.

---

## 12. WORKSPACE APP ACTIONS & ANDROID OPERATING SYSTEM INTENT HANDOFFS

### 12.1 User-Confirmed Handoff Model
When you ask QORIX to draft an email, WhatsApp message, Slack update, SMS, calendar event, or phone call, QORIX prepares the structured payload and renders a visible **Action Card** (e.g., "Open Gmail ↗," "Open WhatsApp ↗," "Add to Calendar ↗," plus a one-tap "Copy" button). QORIX does NOT silently dispatch emails, send chat messages, modify calendar invites, or place phone calls in the background without your explicit tap and final confirmation inside the destination application.

### 12.2 Third-Party Application Dependency
Successful handoff depends on the destination application (Gmail, WhatsApp, Slack, Google Calendar, Messages, or Phone Dialer) being installed, updated, and signed in on your device or browser. Once you tap an Action Card and enter the third-party application, your communication is governed exclusively by that third-party provider's terms of service and privacy policy.

---

## 13. LIVING MEMORY, CHAT HISTORY, LOCAL STORAGE & DATA PORTABILITY

### 13.1 Persistent Chat History and Session Sync
QORIX saves your conversation threads locally in your browser (`localStorage`) or Android Jetpack DataStore, and—when connected to the QORIX Node.js backend (`/api/sessions`) or Cloud Firestore—synchronizes your session ledger so you can resume past conversations from the History drawer at any time.

### 13.2 Living Memory Control
You retain complete control over your Living Memory and Chat History. You may review, edit, clear the current conversation, delete individual sessions, or purge your local permissions and sign-in state directly from the Control Center.

### 13.3 Data Portability via JSON Export
Through the Control Center ("Export Chats"), QORIX enables one-tap portability of your workspace profile, session history, and active conversation ledger in structured JSON format (`qorix_chats_export.json`). Once exported to your device's download directory, you are solely responsible for securing that local file against unauthorized access.

---

## 14. COMPREHENSIVE PRIVACY POLICY & DATA PROTECTION FRAMEWORK

This Privacy Policy forms an integral part of this Master Agreement and explains how TESLOK EDUTECH AI / Athokpam Labs collects, uses, stores, transmits, protects, and deletes personal data when you use QORIX.

### 14.1 Categories of Personal Data Processed
Depending on the features you actively use, QORIX processes the following categories of data:
(a) **Account & Identity Data:** Your Firebase UID, authentication provider (Google or Email), email address, full name entered during calibration, and selected professional or academic role.
(b) **Workspace & Multimodal Content:** Text prompts, AI responses, thinking summaries, boardroom transcripts, Living Memory notes, uploaded photographs, reference images, and PDF files submitted for analysis.
(c) **Voice & Audio Signals:** Real-time speech input captured strictly while a user-initiated microphone session is active, processed by your OS/browser speech recognition engine into text transcripts. QORIX does not maintain a permanent server-side warehouse of raw voice recordings.
(d) **Configuration & Device Preferences:** Selected intelligence mode (Balanced / Thinker / Fast), Live Web Search toggle, Auto-Speak toggle, Agent #9 voice profile, mandatory permission grant flags, Terms acceptance timestamp/version, and user-configured MCP server URLs/tokens stored locally on your device.
(e) **Technical & Diagnostic Telemetry:** Real-time network connectivity state (`ConnectivityManager` / `navigator.onLine`), response latency measurements, and non-sensitive local error classification codes (`DF-NET`, `DF-TMO`, `DF-CAP`, `DF-AUTH`, `DF-PERM`, `DF-HALT`, `DF-INPUT`, `DF-SYS`).

### 14.2 Purpose Limitation & Lawful Processing
We process your data strictly for the following legitimate and explicitly disclosed purposes:
(a) Authenticating your identity, enforcing per-UID workspace isolation, and verifying mandatory post-login permissions and Terms consent;
(b) Routing your prompts, images, and PDFs to configured AI and search providers to generate requested Outputs;
(c) Personalizing Specialist Agent behavior, Agent #9 voice calibration, and Living Memory continuity;
(d) Synchronizing your Chat History, tasks, boardroom summaries, and preferences across sessions;
(e) Diagnosing network failures, preventing automated abuse, enforcing Firebase App Check, and maintaining security audit logs; and
(f) Complying with applicable statutory obligations, lawful court orders, or regulatory directives.

### 14.3 Strict Prohibition on Sale of Personal Data & Behavioral Advertising
TESLOK EDUTECH AI DOES NOT SELL, RENT, LEASE, OR TRADE YOUR PERSONAL DATA, CHAT CONVERSATIONS, UPLOADED PHOTOS, PDF DOCUMENTS, VOICE TRANSCRIPTS, OR MCP CREDENTIALS TO ADVERTISERS, DATA BROKERS, OR UNRELATED THIRD PARTIES. QORIX contains zero third-party ad-tracking SDKs and does not build cross-app behavioral advertising profiles.

### 14.4 Sub-Processors and External AI Providers
To deliver live AI reasoning, multimodal vision, web search, image generation, and cloud authentication, QORIX transmits necessary request payloads over TLS-encrypted connections to specialized infrastructure Sub-Processors listed in **Schedule D** (including Google Firebase, Google Cloud / Vertex AI, Groq, Tavily, and configured image-generation providers). Each Sub-Processor processes transmitted payloads in accordance with its respective enterprise data-processing terms, security controls, and regional compliance frameworks.

### 14.5 International Cross-Border Data Transfers
Because cloud AI inference and Firebase infrastructure operate across globally distributed data centers (including regions in India, the United States, and the European Union), your prompts and synced workspace records may be transferred to and processed in jurisdictions outside your state or country of residence. Where required by law (such as GDPR or India's DPDP Act), we rely on industry-standard contractual safeguards, TLS encryption in transit, and encryption at rest provided by our Tier-1 cloud infrastructure partners.

### 14.6 Data Retention and Deletion Policy
We retain your data only for as long as necessary to provide your workspace or meet legal obligations:
(a) **Active Workspace Records:** Stored in your local device storage and/or per-UID Cloud Firestore namespace until you clear conversations, delete individual sessions/memories, or request full Account erasure.
(b) **Uploaded Images & PDFs:** Transmitted inline for active inference; unless you explicitly save them within a chat session or export them, QORIX does not sell or republish uploaded media.
(c) **Local Preferences & Gate State:** Immediately purged when you tap "Sign Out & Reset Permissions," clear browser site data, or uninstall the Android application.
(d) **Backup & Log Rotation:** Residual encrypted diagnostic logs or infrastructure backups are purged on standard automated rolling cycles not exceeding ninety (90) days unless longer retention is mandated by law.

### 14.7 Information Security Measures
We implement reasonable technical and organizational safeguards proportional to the sensitivity of the platform, including HTTPS/TLS 1.2+ transport encryption, Firebase Authentication token verification, per-UID Firestore security rules, sandboxed HTML preview iframes, Emergency AI Halt controls, and mandatory non-skippable permission verification. However, no electronic transmission or storage system is 100% immune to intrusion; you acknowledge this inherent residual risk when transmitting data over the public internet.

### 14.8 Personal Data Breach Notification
In the event TESLOK EDUTECH AI becomes aware of a confirmed personal data breach affecting user data under our direct operational control, we will investigate promptly, take containment and remediation measures, and notify affected users and competent regulatory authorities (including the Data Protection Board of India or relevant supervisory authorities where required) within the timelines prescribed by applicable law.

---

## 15. REGIONAL PRIVACY RIGHTS & STATUTORY DISCLOSURES

### 15.1 Rights Under India's Digital Personal Data Protection Act, 2023 (DPDP Act)
If you reside in India, you are a "Data Principal" with respect to personal data processed by TESLOK EDUTECH AI as a Data Fiduciary. Subject to statutory conditions, you have the right to:
(a) **Right to Access Information:** Obtain a summary of your personal data being processed, the processing activities undertaken, and the identities of Sub-Processors with whom your data has been shared;
(b) **Right to Correction and Erasure:** Correct inaccurate or misleading personal data, complete incomplete records, update your profile, and request erasure of personal data no longer necessary for the specified purpose;
(c) **Right to Withdraw Consent:** Withdraw your consent at any time with comparable ease to giving consent (including via Control Center → "Sign Out & Reset Permissions" or written notice), noting that withdrawal does not affect the lawfulness of prior processing and will disable features requiring consent;
(d) **Right of Grievance Redressal:** Lodge a complaint with our Grievance Officer (Section 24) and receive a timely response before approaching the Data Protection Board of India; and
(e) **Right to Nominate:** Nominate another individual to exercise your Data Principal rights in the event of death or incapacity, in accordance with rules notified under the DPDP Act.

### 15.2 Rights Under the EU & UK General Data Protection Regulation (GDPR / UK GDPR)
If you are located in the European Economic Area (EEA), Switzerland, or the United Kingdom, our lawful bases for processing include performance of this contract (Article 6(1)(b)), your explicit consent for permissions and personalization (Article 6(1)(a)), legitimate interests in security and abuse prevention (Article 6(1)(f)), and compliance with legal obligations (Article 6(1)(c)). You have the right to request access, rectification, erasure ("right to be forgotten"), restriction of processing, data portability (also available directly via Control Center → Export Chats), objection to processing, and the right to lodge a complaint with your local Data Protection Authority.

### 15.3 Rights Under the California Consumer Privacy Act / CPRA (CCPA)
If you are a California resident, you have the right to: (i) know what categories of personal information we collect, use, and disclose; (ii) request deletion of personal information we maintain about you; (iii) request correction of inaccurate personal information; (iv) opt out of the "sale" or "sharing" of personal information (note: TESLOK EDUTECH AI does NOT sell or share personal information for cross-context behavioral advertising); and (v) exercise your privacy rights free from unlawful discrimination.

---

## 16. INTELLECTUAL PROPERTY RIGHTS, LICENSING & TAKEDOWN POLICY

### 16.1 Proprietary Ownership by TESLOK EDUTECH AI / Athokpam Labs
All rights, title, and interest in and to QORIX—including the QORIX, TESLOK EDUTECH AI, and Athokpam Labs names, trademarks, trade dress, the official QORIX bull emblem and logo, the nine (9) original animated Specialist Agent mascot designs and eye-tracking artworks, UI/UX layouts, Liquid Glass styling, Kotlin/Jetpack Compose source code, backend server architecture, and documentation—are owned exclusively by **Bishanta Athokpam / Athokpam Labs / TESLOK EDUTECH AI** and protected under the Indian Copyright Act, 1957, the Trade Marks Act, 1999, and international intellectual property treaties.

### 16.2 Limited License Granted to Users
Subject to your strict compliance with this Agreement, TESLOK EDUTECH AI grants you a personal, limited, non-exclusive, non-transferable, non-sublicensable, revocable license to install, access, and use QORIX on compatible devices that you own or control for your personal, educational, research, or internal business productivity. Except as expressly permitted by applicable law or an accompanying open-source notice, you may not sell, resell, white-label, lease, reverse-engineer, decompile, disassemble, or strip copyright/attribution notices from QORIX.

### 16.3 User Content Ownership and Operational License
As between you and TESLOK EDUTECH AI, you retain full ownership of all original User Content you submit to QORIX and, to the maximum extent permitted by applicable law, all original Outputs generated specifically in response to your prompts. To operate the Service, you grant TESLOK EDUTECH AI a limited, worldwide, non-exclusive, royalty-free technical license solely to transmit, encode, format, display, synchronize, and process your User Content through our infrastructure and configured Sub-Processors as necessary to deliver QORIX's features to you.

### 16.4 Feedback and Feature Suggestions
If you voluntarily provide suggestions, bug reports, UI ideas, or enhancement proposals regarding QORIX ("Feedback"), you agree that TESLOK EDUTECH AI may use, implement, and incorporate such Feedback into future releases without obligation, restriction, or compensation to you.

### 16.5 Copyright & Intellectual Property Takedown Procedure
We respect intellectual property rights and comply with notice-and-takedown procedures under the Indian Copyright Act, 1957, the Information Technology (Intermediary Guidelines and Digital Media Ethics Code) Rules, 2021, and the U.S. Digital Millennium Copyright Act (DMCA). If you believe any hosted material infringes your copyright or trademark, submit a written notice to our Grievance Officer (Section 24) containing: (i) identification of the protected work; (ii) precise location of the allegedly infringing material; (iii) your contact details; (iv) a good-faith statement of unauthorized use; and (v) your physical or electronic signature.

---

## 17. ACCEPTABLE USE POLICY (AUP) & PROHIBITED CONDUCT

You agree to use QORIX responsibly, lawfully, and ethically. You shall NOT, directly or indirectly, use any Specialist Agent, Image Studio, Live Board Call, Power-Button Overlay, or MCP integration to:

17.1 **Unlawful Activity:** Violate any applicable local, state, national, or international law, statute, ordinance, or regulation, including the Indian Penal Code / Bharatiya Nyaya Sanhita (BNS), Information Technology Act, 2000, or export-control laws.

17.2 **Child Exploitation & Non-Consensual Harm:** Generate, upload, request, store, or distribute Child Sexual Abuse Material (CSAM), child sexual exploitation, non-consensual intimate imagery (NCII), sexualized depictions of minors, or sexually explicit deepfakes.

17.3 **Violence, Self-Harm & Dangerous Weapons:** Solicit or generate actionable instructions for terrorism, violent crime, mass-casualty weapons (CBRN), explosives, suicide, or self-harm.

17.4 **Cyberattacks & Malicious Code:** Develop, obfuscate, or deploy malware, ransomware, spyware, keyloggers, credential-harvesting phishing kits, automated vulnerability exploits, or distributed denial-of-service (DDoS) tools using #4 Coding Agent or #8 Security Agent.

17.5 **Security & Architecture Tampering:** Attempt to bypass the mandatory post-login permissions gate or Terms acceptance screen, circumvent Firebase App Check, probe other users' Firestore UIDs, extract system prompts for malicious exploitation, or reverse-engineer proprietary service endpoints.

17.6 **Abusive Automation & Quota Exhaustion:** Run unauthorized bots, headless scrapers, or scripted bulk requests that overload Firebase AI Logic, Gemini, Groq, Tavily, or image-generation quotas, or resell QORIX API access as a competing automated service.

17.7 **Spam, Harassment & Deception:** Dispatch unsolicited bulk spam, phishing messages, hate speech, targeted harassment, or fraudulent impersonations via Gmail, WhatsApp, Slack, SMS, or external MCP tools.

17.8 **High-Risk Automated Decision-Making:** Use QORIX as the sole automated decision-maker in life-critical or legally consequential domains—including clinical triage, autonomous vehicle or industrial control, credit scoring, employment termination, criminal justice risk scoring, or biometric surveillance—without qualified human oversight and independent validation.

Violation of any provision of this Section 17 constitutes a material breach of this Agreement and may result in immediate account termination and, where legally required, reporting to law-enforcement authorities.

---

## 18. SERVICE AVAILABILITY, BETA FEATURES, UPDATES & MODIFICATIONS

### 18.1 Connectivity Dependency and Offline Handling
Core QORIX capabilities—including Firebase Authentication, Cloud Firestore synchronization, live Gemini/Groq inference, Tavily Web Search, Image Studio, and remote MCP handshakes—require active internet connectivity. While QORIX provides live connectivity detection and structured offline diagnostics (Schedule E), TESLOK EDUTECH AI does not guarantee 100% uptime, uninterrupted availability, or zero latency.

### 18.2 Model Failover and Evolving Capabilities
Because third-party AI providers periodically deprecate older model versions, adjust rate limits, or update safety policies, TESLOK EDUTECH AI reserves the right to add, upgrade, swap, or retire underlying AI models (such as automatic Groq model discovery or Gemini/Imagen failover), adjust token budgets, or modify features at any time to preserve service continuity and quality.

### 18.3 Beta and Experimental Modules
Features labeled "Preview," "Beta," "Experimental," or "Studio" are offered for evaluation and early adoption and may undergo breaking changes, intermittent resets, or revised rate limits without prior notice.

### 18.4 Amendments to This Agreement
We may revise this Master Agreement and Privacy Policy from time to time to reflect new QORIX features, legal enactments, or security improvements. Material updates will be identified by a new version number and effective date inside the Control Center and Onboarding Gate, and—where required by law—will require renewed affirmative acceptance upon your next sign-in. Continued use of QORIX following the effective date of non-material updates constitutes acceptance of the revised Terms.

---

## 19. DISCLAIMER OF WARRANTIES

TO THE MAXIMUM EXTENT PERMITTED BY APPLICABLE LAW, QORIX, ALL NINE SPECIALIST AGENTS, THINKER MODE, LIVE WEB SEARCH, PHOTO VISION, PDF ANALYSIS AND EXPORT, QORIX IMAGE STUDIO, LIVE EXECUTIVE BOARD CALL, THE POWER-BUTTON DIGITAL ASSISTANT OVERLAY, THE CONTROL CENTER, THE MODEL CONTEXT PROTOCOL (MCP) CLIENT, WORKSPACE APP ACTIONS, AND ALL OUTPUTS ARE PROVIDED STRICTLY ON AN **"AS IS"** AND **"AS AVAILABLE"** BASIS, WITH ALL FAULTS AND WITHOUT WARRANTY OF ANY KIND.

TESLOK EDUTECH AI, ATHOKPAM LABS, BISHANTA ATHOKPAM, AND THEIR CONTRIBUTORS EXPRESSLY DISCLAIM ALL WARRANTIES, WHETHER EXPRESS, IMPLIED, STATUTORY, OR ARISING FROM COURSE OF DEALING OR USAGE OF TRADE, INCLUDING WITHOUT LIMITATION IMPLIED WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE, TITLE, NON-INFRINGEMENT, FACTUAL ACCURACY, COMPLETENESS, QUIET ENJOYMENT, SYSTEM INTEGRATION, AND UNINTERRUPTED OR ERROR-FREE OPERATION. WE DO NOT WARRANT THAT AI-GENERATED OUTPUTS, SOURCE CODE, IMAGES, OR THIRD-PARTY MCP RESPONSES WILL BE ACCURATE, RELIABLE, SECURE, FREE OF DEFECTS, OR SUITABLE FOR YOUR SPECIFIC ACADEMIC, COMMERCIAL, LEGAL, MEDICAL, OR TECHNICAL REQUIREMENTS.

---

## 20. LIMITATION OF LIABILITY & ALLOCATION OF RISK

### 20.1 Exclusion of Consequential and Indirect Damages
TO THE FULLEST EXTENT PERMITTED BY APPLICABLE LAW, IN NO EVENT SHALL TESLOK EDUTECH AI, ATHOKPAM LABS, BISHANTA ATHOKPAM, OR THEIR AFFILIATES, LICENSORS, OR CONTRIBUTORS BE LIABLE FOR ANY INDIRECT, INCIDENTAL, SPECIAL, CONSEQUENTIAL, EXEMPLARY, OR PUNITIVE DAMAGES—INCLUDING WITHOUT LIMITATION LOSS OF PROFITS, LOSS OF REVENUE, LOSS OF BUSINESS OPPORTUNITIES, LOSS OF GOODWILL, LOSS OR CORRUPTION OF DATA, EXAMINATION RESULTS, ACADEMIC PENALTIES, THIRD-PARTY API BILLING OVERAGES, SYSTEM DOWNTIME, OR PROCUREMENT OF SUBSTITUTE SERVICES—ARISING OUT OF OR RELATED TO YOUR ACCESS TO, USE OF, OR INABILITY TO USE QORIX, AI OUTPUTS, GENERATED CODE, GENERATED IMAGES, THIRD-PARTY MCP SERVERS, OR WORKSPACE APP ACTIONS, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGES AND REGARDLESS OF THE LEGAL THEORY (CONTRACT, TORT, NEGLIGENCE, STRICT LIABILITY, OR STATUTE).

### 20.2 Aggregate Monetary Liability Cap
TO THE FULLEST EXTENT PERMITTED BY APPLICABLE LAW, THE TOTAL CUMULATIVE AGGREGATE LIABILITY OF TESLOK EDUTECH AI, ATHOKPAM LABS, AND BISHANTA ATHOKPAM FOR ALL CLAIMS ARISING OUT OF OR RELATING TO THIS AGREEMENT OR QORIX SHALL NOT EXCEED THE GREATER OF: (A) THE TOTAL FEES ACTUALLY PAID BY YOU DIRECTLY TO TESLOK EDUTECH AI FOR QORIX DURING THE TWELVE (12) MONTHS IMMEDIATELY PRECEDING THE EVENT GIVING RISE TO LIABILITY; OR (B) FIVE THOUSAND INDIAN RUPEES (INR 5,000) / ONE HUNDRED UNITED STATES DOLLARS (USD 100) IF YOU USE QORIX FREE OF CHARGE.

### 20.3 Basis of the Bargain & Statutory Carve-Outs
You acknowledge that QORIX is offered at accessible or free pricing in express reliance upon the warranty disclaimers and liability limitations in Sections 19 and 20, which form an essential basis of the bargain between the parties. Nothing in this Agreement limits or excludes liability that cannot be lawfully limited or excluded under mandatory consumer protection laws in your jurisdiction (such as liability for fraud, willful misconduct, or statutory consumer rights that cannot be waived by contract).

---

## 21. INDEMNIFICATION & HOLD HARMLESS

You agree to defend, indemnify, and hold harmless TESLOK EDUTECH AI, Athokpam Labs, Bishanta Athokpam, and their affiliates, officers, partners, and contributors from and against any and all third-party claims, demands, regulatory inquiries, damages, losses, liabilities, judgments, fines, costs, and reasonable attorneys' fees arising out of or resulting from:
(a) Any User Content, photograph, reference image, or PDF document you upload, customize, or publish using QORIX;
(b) Your breach of this Agreement, the Acceptable Use Policy, or any applicable law or third-party right (including copyright, trademark, privacy, or publicity rights);
(c) Your configuration, token custody, or invocation of external Model Context Protocol (MCP) servers or self-hosted backend deployments;
(d) Any email, WhatsApp message, Slack post, SMS, calendar invite, or phone call you transmit through third-party applications via Workspace App Actions; or
(e) Your deployment of AI-generated source code or reliance on AI-generated outputs in commercial, academic, or production environments without independent verification.

---

## 22. GOVERNING LAW, DISPUTE RESOLUTION & JURISDICTION

### 22.1 Governing Law
This Master Agreement, its interpretation, performance, and any non-contractual obligations arising out of or in connection with QORIX shall be governed by and construed exclusively in accordance with the substantive laws of the Republic of India, without regard to conflict-of-law principles.

### 22.2 Mandatory 30-Day Good-Faith Informal Resolution
Before initiating any formal arbitration, court proceeding, or regulatory complaint (except where immediate injunctive relief is necessary to prevent irreparable intellectual property or security harm), you agree to submit a written Notice of Dispute to TESLOK EDUTECH AI (Section 24) describing the nature of the issue, relevant account email, and requested relief. Both parties shall negotiate in good faith for thirty (30) calendar days from receipt of the Notice to reach an amicable resolution.

### 22.3 Exclusive Jurisdiction and Arbitration Option
Subject to Section 22.2:
(a) All unresolved disputes arising out of or relating to this Agreement or QORIX shall be subject to the exclusive jurisdiction of the competent courts located in **Imphal, Manipur, India**;
(b) Where both parties mutually elect or where applicable to commercial/organizational accounts, unresolved disputes may be referred to binding arbitration seated in Imphal, Manipur, India, conducted in the English language by a sole arbitrator appointed in accordance with the **Arbitration and Conciliation Act, 1996** (as amended); and
(c) Nothing in this Section deprives an individual consumer of mandatory statutory remedies or local court rights guaranteed by non-waivable consumer protection legislation in their jurisdiction of residence.

---

## 23. GENERAL PROVISIONS & MISCELLANEOUS TERMS

### 23.1 Entire Agreement
This Master Agreement, together with Schedules A through E and any explicit in-app version notices, constitutes the entire agreement between you and TESLOK EDUTECH AI regarding QORIX and supersedes all prior oral or written understandings, draft policies, or earlier Terms versions (including Versions 1.0 and 2.0).

### 23.2 Severability
If any court or tribunal of competent jurisdiction holds any provision of this Agreement invalid, illegal, or unenforceable, that provision shall be enforced to the maximum extent permissible to reflect the original intent of the parties, and all remaining provisions shall continue in full force and effect.

### 23.3 No Waiver
No failure or delay by TESLOK EDUTECH AI in exercising any right, power, or remedy under this Agreement shall operate as a waiver thereof, nor shall any single or partial exercise preclude any other or further exercise of any right or remedy.

### 23.4 Assignment
You may not assign or transfer this Agreement or your Account rights without our prior written consent. TESLOK EDUTECH AI may freely assign or transfer this Agreement in connection with a corporate incorporation, merger, acquisition, restructuring, or transfer of platform assets, subject to continued protection of your privacy rights.

### 23.5 Force Majeure
TESLOK EDUTECH AI shall not be liable for any delay, degradation, or failure in performance resulting from causes beyond its reasonable control, including acts of God, natural disasters, war, civil unrest, regional telecommunications or internet shutdowns, power grid failures, cloud provider outages, upstream AI API rate-limit or deprecation events, or governmental orders.

### 23.6 Survival
All provisions which by their nature should survive termination—including Sections 5 (Output Limitations), 7.2–7.4 (Image Rights), 9.2 (Code Deployment Liability), 14–16 (Privacy & IP), 19 (Disclaimers), 20 (Limitation of Liability), 21 (Indemnification), 22 (Governing Law), and 23 (General Provisions)—shall remain binding following account deletion or uninstallation.

### 23.7 Electronic Communications and Language
You consent to receive all legal notices, policy updates, and security alerts electronically via in-app banners, the Control Center, or your registered Account email address. This Agreement is drafted in the English language; if translated into any other language for convenience, the English version shall prevail to the extent of any inconsistency.

---

## 24. GRIEVANCE REDRESSAL, PRIVACY REQUESTS & OFFICIAL CONTACT INFORMATION

In accordance with the Information Technology (Intermediary Guidelines and Digital Media Ethics Code) Rules, 2021 and India's Digital Personal Data Protection Act, 2023, you may direct any legal notice, privacy or data-erasure request, parental-consent verification, copyright takedown notice, or security disclosure to:

- **Entity / Brand:** TESLOK EDUTECH AI (Athokpam Labs)
- **Founder & Designated Grievance Contact:** Bishanta Athokpam
- **Application:** QORIX (`com.aistudio.deepfind.kqvxzm`)
- **Location:** Imphal, Manipur, India
- **Effective Policy Version:** QORIX Master Terms & Privacy Policy v3.0 (December 24, 2026)

**Grievance Response Timelines:** We aim to acknowledge receipt of formal privacy or grievance communications within forty-eight (48) hours and resolve verified requests within fifteen (15) to thirty (30) days, or shorter statutory periods where mandated by applicable law.

---

## SCHEDULE A — NINE-SPECIALIST AGENT GOVERNANCE & RESPONSIBILITY MATRIX

Each Specialist Agent within QORIX operates with a defined functional scope, visual identity, and user-oversight boundary:

1. **#1 CEO Agent (Executive Strategy & Chair):** Leads executive synthesis, multi-agent task decomposition, priority alignment, and Live Executive Board Call moderation. Does not replace corporate fiduciary duties, statutory board resolutions, or formal business counsel.
2. **#2 Research Agent (Deep Literature & Web Synthesis):** Coordinates structured multi-source investigations and Live Web Search synthesis. Users must independently verify primary citations, publication dates, and statistical claims before publication.
3. **#3 Math Agent (Formal Reasoning & Computation):** Supports symbolic derivations, quantitative checks, and step-by-step mathematical proofs. Users must double-check critical engineering, accounting, or exam calculations independently.
4. **#4 Coding Agent (Full-Stack Architecture & Live Preview):** Generates frontend (HTML/CSS/JS, React, Next.js, TypeScript, Kotlin/Compose, Flutter), backend (Node.js, Express, FastAPI, Go, Django), database schemas (PostgreSQL, Firestore, MongoDB, Redis), and DevOps configurations, with sandboxed live HTML/SVG preview. All generated code must be reviewed, security-tested, and license-checked before production use.
5. **#5 Exam Agent (Academic Coaching & Study Planning):** Produces study roadmaps, concept breakdowns, previous-year question drills, and marking-scheme evaluations strictly for lawful educational preparation. Must never be used for examination misconduct.
6. **#6 Analyst Agent (Decision Trade-Offs & Risk Modeling):** Builds comparative matrices, scenario estimates, and assumption stress-tests. Does not provide licensed financial, tax, audit, or investment advice.
7. **#7 Creative Agent (Editorial Drafting & Image Studio):** Assists with narrative writing, communications refinement, and QORIX Image Studio prompt/reference-photo orchestration. Users bear responsibility for copyright clearance, likeness consent, and truthful disclosure of AI-generated media.
8. **#8 Security Agent (Privacy Hygiene & Governance):** Assists with permission reviews, audit-log inspection, secure-coding checklists, and Emergency AI Halt governance. Does not substitute for accredited penetration testing, SOC 2/ISO 27001 audits, or legal compliance certification.
9. **#9 Personal Assistant (Daily Coordination & Voice Studio):** Coordinates Living Memory, Power-Button Digital Assistant interactions, Workspace App Actions, and customizable 5-mode Voice Style Studio (Warm Executive, Crisp Briefing, Calm Companion, Energetic Coach, Deep Studio).

---

## SCHEDULE B — MODEL CONTEXT PROTOCOL (MCP) TECHNICAL & SECURITY DISCLOSURE

- **Protocol Standard:** JSON-RPC 2.0 over Streamable HTTP and Server-Sent Events (SSE), `protocolVersion: "2024-11-05"`.
- **Client Identity:** `QORIX 3.0.0` (Android & Companion Workspace).
- **Lifecycle Handshake:** (1) `initialize` to negotiate capabilities; (2) `tools/list` to enumerate available server tools; (3) `tools/call` strictly when invoked by user workflows.
- **Credential Custody:** Endpoint URLs and optional Bearer tokens are stored locally on your device (Jetpack DataStore / browser storage) and transmitted only to the specific endpoint URL you configured.
- **Supported Blueprints:** Slack MCP, Gmail & Workspace MCP, GitHub MCP, Notion MCP, PostgreSQL / Database MCP, and Custom HTTPS MCP endpoints.
- **Mandatory Security Hygiene:** Enforce HTTPS (`https://`) for all remote endpoints, apply read-only or least-privilege tokens, rotate credentials periodically, and disable unused MCP integrations in the Control Center.

---

## SCHEDULE C — ANDROID PERMISSIONS, RUNTIME CONTROLS & WORKSPACE INTENT DISCLOSURE

QORIX declares and requests only the permissions required to operate its full-control workspace:

1. **`android.permission.INTERNET` & `android.permission.ACCESS_NETWORK_STATE`:** Required for Firebase Authentication, Cloud Firestore sync, live AI and search API calls, MCP JSON-RPC 2.0 requests, and real-time offline detection.
2. **`android.permission.RECORD_AUDIO` (Mandatory Post-Login Gate):** Required strictly for user-initiated microphone dictation in Companion Chat, Live Executive Board Call, and the Power-Button Digital Assistant overlay. Never used for covert background recording.
3. **`android.permission.READ_MEDIA_IMAGES` (Android 13+) / `android.permission.READ_EXTERNAL_STORAGE` (Android 12 and below, `maxSdkVersion="32"`):** Required to attach photographs for Multimodal Vision, upload reference photos inside QORIX Image Studio, and access local PDF documents for analysis.
4. **`android.permission.POST_NOTIFICATIONS` (Android 13+):** Required to deliver assistant status updates, action-card reminders, and permission/security alerts.
5. **`android.permission.BIND_VOICE_INTERACTION` (System-Bound Service):** Enables Android OS to bind `DeepfindVoiceInteractionService` solely after you manually select QORIX as your Default Digital Assistant in Android Settings.
6. **`<queries>` Package Visibility Declarations:** Declared exclusively so `WorkspaceActionRouter` can verify whether Gmail, Email clients, Slack, WhatsApp, SMS apps, Calendar apps, or Phone Dialer are installed before launching a user-tapped Action Card.

---

## SCHEDULE D — SUB-PROCESSOR & EXTERNAL AI PROVIDER TRANSPARENCY SCHEDULE

To operate QORIX's real-time workspace features, limited request payloads may be processed by the following infrastructure and AI Sub-Processors:

| Sub-Processor / Provider | Functional Role in QORIX | Categories of Data Processed | Transport Security |
| :--- | :--- | :--- | :--- |
| **Google Firebase (Auth, Firestore, App Check)** | User authentication, per-UID database isolation, integrity verification | Firebase UID, email, display name, synced workspace collections | TLS 1.2+ & Encryption at Rest |
| **Google Cloud / Vertex AI (Gemini & Imagen)** | Multimodal text, photo vision, PDF analysis, Thinker Mode & HD image synthesis | Active prompt text, inline base64 images/PDFs, image prompts | TLS 1.2+ HTTPS |
| **Groq Cloud API** | High-speed open-weight LLM inference and low-latency failover | Active prompt text and recent conversation context | TLS 1.2+ HTTPS |
| **Tavily Search API** | Real-time public web search when Live Web Search is toggled ON | Search query strings derived from user prompt | TLS 1.2+ HTTPS |
| **Configured Image / FLUX Endpoints** | Fallback or studio image rendering when invoked by user | Image generation prompt, style, and aspect ratio parameters | TLS 1.2+ HTTPS |
| **User-Configured MCP Servers** | Optional external tool integration configured solely by the user | JSON-RPC tool arguments and user-supplied Bearer token | User-enforced HTTPS |

---

## SCHEDULE E — DIAGNOSTIC ERROR CODE & SYSTEM NOTICE REFERENCE

QORIX surfaces transparent, non-sensitive local status codes so users can immediately diagnose operational issues:

- **`DF-NET` (Network Unavailable):** Device is offline or cannot reach required cloud endpoints; verify Wi-Fi or mobile data connectivity.
- **`DF-TMO` (Request Timeout):** An upstream AI, search, or MCP endpoint exceeded the response timeout window; retry or switch to Fast mode in the Control Center.
- **`DF-CAP` (Quota or Capacity Limit):** An upstream AI or search provider returned a rate-limit or capacity restriction; QORIX automatically attempts configured failover where available.
- **`DF-AUTH` (Authentication Required):** Session token expired or invalid; sign in again via Google or Email authentication.
- **`DF-PERM` (Permission Required):** A mandatory runtime permission (Microphone, Media/Photos, or Notifications) is not granted; complete the Permissions Gate or re-enable permissions in OS Settings.
- **`DF-HALT` (Emergency AI Halt Active):** Outbound AI execution is paused by your user-controlled Emergency AI Halt switch; resume inference in Settings when ready.
- **`DF-INPUT` (Invalid Input or File Limit):** Input validation failed (e.g., invalid email format, short password, missing calibration name, or attachment exceeding the 12 MB size limit).
- **`DF-SYS` (Unexpected System Error):** An unexpected local or upstream runtime exception occurred; retry the action or inspect diagnostics.

---

**END OF QORIX MASTER TERMS AND CONDITIONS, ACCEPTABLE USE POLICY & PRIVACY POLICY (VERSION 3.0)**
*Copyright © 2026 TESLOK EDUTECH AI · Athokpam Labs · Founder: Bishanta Athokpam. All Rights Reserved.*
