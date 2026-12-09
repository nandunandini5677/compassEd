package com.example.data.repository

import com.example.data.local.CompassDao
import com.example.data.local.DailyFocusTaskEntity
import com.example.data.local.GuidanceStepEntity
import com.example.data.local.MilestoneEntity
import com.example.data.local.RoadmapEntity
import com.example.data.local.RoadmapGuidanceEntity
import com.example.data.local.RoadmapResourceEntity
import com.example.data.local.StageEntity
import com.example.data.local.SubtopicEntity
import com.example.data.local.TopicEntity

object CurriculumSeeder {

    suspend fun seedIfEmpty(dao: CompassDao) {
        if (dao.getRoadmapCount() > 0) return

        val now = 1_765_000_000_000L

        val roadmaps = listOf(
            RoadmapEntity(
                id = "sas-2027",
                code = "SAS-2027",
                title = "State Administrative Services",
                sector = "GOVERNMENT",
                sectorBadgeLabel = "Government",
                sectorFullLabel = "Government Sector",
                description = "Constitutional law, public administration, GS papers, and interview prep with weekly syllabus checkpoints.",
                timelineShort = "24 wks",
                timelineFull = "24 weeks",
                weeklyHours = 10,
                totalStages = 4,
                declaredTotalTopics = 28,
                baselineCompletedOffset = 8,
                weeksLeft = 10,
                isActive = true,
                isPrimary = true,
                createdAt = now
            ),
            RoadmapEntity(
                id = "esr-2027",
                code = "ESR-2027",
                title = "Embedded Systems & Robotics",
                sector = "PRIVATE",
                sectorBadgeLabel = "Private Sector",
                sectorFullLabel = "Private Sector",
                description = "Master C/C++, real-time operating systems, sensor interfacing, and PCB prototyping for hardware roles.",
                timelineShort = "16 wks",
                timelineFull = "16 weeks",
                weeklyHours = 12,
                totalStages = 3,
                declaredTotalTopics = 20,
                baselineCompletedOffset = 0,
                weeksLeft = 10,
                isActive = true,
                isPrimary = false,
                createdAt = now - 10_000L
            ),
            RoadmapEntity(
                id = "ppf-2027",
                code = "PPF-2027",
                title = "Public Policy Fellow",
                sector = "GOVERNMENT",
                sectorBadgeLabel = "Government",
                sectorFullLabel = "Government Sector",
                description = "Policy evaluation, microeconomics, legislative drafting, and field impact case studies.",
                timelineShort = "12 wks",
                timelineFull = "12 weeks",
                weeklyHours = 8,
                totalStages = 3,
                declaredTotalTopics = 16,
                baselineCompletedOffset = 0,
                weeksLeft = 12,
                isActive = false,
                isPrimary = false,
                createdAt = now - 20_000L
            ),
            RoadmapEntity(
                id = "uxr-2027",
                code = "UXR-2027",
                title = "UX Research & Product",
                sector = "PRIVATE",
                sectorBadgeLabel = "Private Sector",
                sectorFullLabel = "Private Sector",
                description = "User interviews, usability testing, research synthesis, and building a portfolio case study.",
                timelineShort = "14 wks",
                timelineFull = "14 weeks",
                weeklyHours = 9,
                totalStages = 3,
                declaredTotalTopics = 18,
                baselineCompletedOffset = 0,
                weeksLeft = 14,
                isActive = false,
                isPrimary = false,
                createdAt = now - 30_000L
            )
        )

        val stages = listOf(
            // SAS Stages
            StageEntity("sas-stage-1", "sas-2027", 1, 1, "Stage 1: Constitutional Foundations", 6, 6),
            StageEntity("sas-stage-2", "sas-2027", 2, 2, "Public Administration & Policy", 6, 8),
            StageEntity("sas-stage-3", "sas-2027", 3, 3, "Stage 3: Quantitative Aptitude & Ethics", 6, 6),
            StageEntity("sas-stage-4", "sas-2027", 4, 4, "Stage 4: Prelims Mocks & Interview Prep", 6, 8),

            // ESR Stages
            StageEntity("esr-stage-1", "esr-2027", 1, 1, "Stage 1: Embedded C & Architecture", 5, 6),
            StageEntity("esr-stage-2", "esr-2027", 2, 2, "RTOS & Communication Protocols", 6, 8),
            StageEntity("esr-stage-3", "esr-2027", 3, 3, "Stage 3: PCB Layout & Robotics Capstone", 5, 6),

            // PPF Stages
            StageEntity("ppf-stage-1", "ppf-2027", 1, 1, "Stage 1: Applied Microeconomics & Governance", 4, 5),
            StageEntity("ppf-stage-2", "ppf-2027", 2, 2, "Legislative Drafting & Regulatory Analysis", 4, 6),
            StageEntity("ppf-stage-3", "ppf-2027", 3, 3, "Stage 3: Field Evaluation & Policy Memo", 4, 5),

            // UXR Stages
            StageEntity("uxr-stage-1", "uxr-2027", 1, 1, "Stage 1: Generative Research & Interviews", 4, 6),
            StageEntity("uxr-stage-2", "uxr-2027", 2, 2, "Usability Testing & Synthesis", 5, 6),
            StageEntity("uxr-stage-3", "uxr-2027", 3, 3, "Stage 3: Portfolio Case Study & Readouts", 5, 6)
        )

        val topics = mutableListOf<TopicEntity>()

        // SAS Stage 1 (6/6 completed)
        val sasStage1Titles = listOf(
            "Preamble & Fundamental Rights",
            "Directive Principles of State Policy",
            "Parliamentary System & Federalism",
            "Union Executive & Cabinet Committees",
            "Supreme Court & Judicial Review",
            "Emergency Provisions & Constitutional Bodies"
        )
        sasStage1Titles.forEachIndexed { idx, title ->
            topics += TopicEntity(
                id = "sas-1-${idx + 1}",
                roadmapId = "sas-2027",
                stageId = "sas-stage-1",
                orderIndex = idx + 1,
                code = "SAS-1.${idx + 1}",
                title = title,
                subtitle = "Core Constitutional Law • 3 hrs",
                description = "Master foundational constitutional articles, landmark judgments, and legislative checks for $title.",
                estimatedHours = 3f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Indian Polity — M. Laxmikanth",
                studyMaterialSubtitle = "Chapters ${idx + 3}–${idx + 5} • Summary Notes"
            )
        }

        // SAS Stage 2 (4/8 completed — District Governance, Public Finance, Administrative Law + others)
        topics += listOf(
            TopicEntity(
                id = "sas-2-1",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 10,
                code = "SAS-2.1",
                title = "District Governance & Local Bodies",
                subtitle = "73rd & 74th Amendments • 3 hrs",
                description = "Explore Panchayati Raj institutions, municipal devolution, district collector powers, and state finance commissions.",
                estimatedHours = 3f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "Focus on Eleventh & Twelfth Schedules.",
                studyMaterialTitle = "2nd ARC Report: Local Governance",
                studyMaterialSubtitle = "Summary Brief • 14-page PDF"
            ),
            TopicEntity(
                id = "sas-2-2",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 11,
                code = "SAS-2.2",
                title = "Indian Economy: Fiscal Deficit Basics",
                subtitle = "Revenue budgets & FRBM targets • 2.5 hrs",
                description = "Analyze primary vs. fiscal deficit, FRBM escape clauses, and state borrowing ceilings.",
                estimatedHours = 2.5f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Economic Survey Fiscal Chapter",
                studyMaterialSubtitle = "Ministry of Finance • Key Tables"
            ),
            TopicEntity(
                id = "sas-2-3",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 12,
                code = "SAS-2.3",
                title = "Civil Service Conduct & Accountability",
                subtitle = "Citizen charters & RTI Act • 2.5 hrs",
                description = "Study transparency mechanisms, Right to Information timelines, and administrative vigilance frameworks.",
                estimatedHours = 2.5f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "RTI & Citizen Charter Compendium",
                studyMaterialSubtitle = "DARPG Handbook • Case Studies"
            ),
            TopicEntity(
                id = "sas-2-3b",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 13,
                code = "SAS-2.3B",
                title = "Public Sector Undertakings & Reform",
                subtitle = "Governance boards & PPP models • 2 hrs",
                description = "Examine state PSU restructuring, public-private partnerships, and viability gap funding.",
                estimatedHours = 2f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Infrastructure PPP Compendium",
                studyMaterialSubtitle = "NITI Aayog • Reference Guide"
            ),
            TopicEntity(
                id = "sas-2-4",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 14,
                code = "SAS-2.4",
                title = "Public Finance & State Budgeting",
                subtitle = "Fiscal policy, audit reports, grants • 4 hrs",
                description = "Understand how state governments plan revenue, manage fiscal deficits, and allocate grants across public departments.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "State Finance & FRBM Act Summary",
                studyMaterialSubtitle = "PRS Legislative Research • 18-page PDF"
            ),
            TopicEntity(
                id = "sas-2-5",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 15,
                code = "SAS-2.5",
                title = "Administrative Law & Tribunals",
                subtitle = "Delegated legislation, judicial review • 3.5 hrs",
                description = "Learn principles of natural justice, administrative tribunals under Articles 323A/323B, and writ remedies.",
                estimatedHours = 3.5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Administrative Law Essentials",
                studyMaterialSubtitle = "Case Digest • Landmark Rulings"
            ),
            TopicEntity(
                id = "sas-2-6",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 16,
                code = "SAS-2.6",
                title = "Constitutional Amendments 42nd & 44th",
                subtitle = "State Administrative Services • 45 min reading",
                description = "Compare changes to fundamental rights, judicial powers, and cabinet advice under the 42nd and 44th Amendments.",
                estimatedHours = 1.5f,
                isCompleted = false,
                isBookmarked = true,
                userNotes = "",
                studyMaterialTitle = "Constitutional Amendment Comparison Table",
                studyMaterialSubtitle = "Revision Sheet • 6-page Guide"
            ),
            TopicEntity(
                id = "sas-2-7",
                roadmapId = "sas-2027",
                stageId = "sas-stage-2",
                orderIndex = 17,
                code = "SAS-2.7",
                title = "E-Governance & Digital Public Infra",
                subtitle = "Service delivery & data protection • 2.5 hrs",
                description = "Review digital citizen portals, direct benefit transfers, and public data governance.",
                estimatedHours = 2.5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Digital Governance Casebook",
                studyMaterialSubtitle = "NeGD Brief • 12-page PDF"
            )
        )

        // SAS Stage 3 (0/6)
        val sasStage3Titles = listOf(
            "Data Interpretation & Statistical Reasoning",
            "Ethics, Integrity & Probity in Public Life",
            "Administrative Case Studies & Conflict Resolution",
            "Emotional Intelligence in Field Leadership",
            "Quantitative Aptitude & Percentage Models",
            "Logical Deduction & Policy Decision Trees"
        )
        sasStage3Titles.forEachIndexed { idx, title ->
            topics += TopicEntity(
                id = "sas-3-${idx + 1}",
                roadmapId = "sas-2027",
                stageId = "sas-stage-3",
                orderIndex = 20 + idx,
                code = "SAS-3.${idx + 1}",
                title = title,
                subtitle = "Aptitude & GS Paper IV • 3 hrs",
                description = "Practice structured decision frameworks and timed analytical exercises for $title.",
                estimatedHours = 3f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Ethics & Aptitude Workbook",
                studyMaterialSubtitle = "Practice Set ${idx + 1} • 20 Problems"
            )
        }

        // SAS Stage 4 (0/4)
        val sasStage4Titles = listOf(
            "Full-Length Prelims GS Mock I",
            "Mains Essay & Answer Writing Sprint",
            "State Current Affairs & Schemes Digest",
            "Board Interview & DAF Simulation"
        )
        sasStage4Titles.forEachIndexed { idx, title ->
            topics += TopicEntity(
                id = "sas-4-${idx + 1}",
                roadmapId = "sas-2027",
                stageId = "sas-stage-4",
                orderIndex = 30 + idx,
                code = "SAS-4.${idx + 1}",
                title = title,
                subtitle = "Mock & Interview Prep • 4 hrs",
                description = "Timed simulation and structured self-review for $title.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Mock Assessment & Rubric Guide",
                studyMaterialSubtitle = "Previous Year Question Bank"
            )
        }

        // ESR Topics (7/20 completed)
        val esrStage1Titles = listOf(
            "Pointers, Memory & Bitwise C",
            "ARM Cortex-M Register Map",
            "GPIO & Timer Interrupts Lab",
            "ADC Sampling & PWM Motor Control",
            "Startup Code & Linker Scripts",
            "Oscilloscope & Logic Analyzer Debugging"
        )
        esrStage1Titles.forEachIndexed { idx, title ->
            topics += TopicEntity(
                id = "esr-1-${idx + 1}",
                roadmapId = "esr-2027",
                stageId = "esr-stage-1",
                orderIndex = idx + 1,
                code = "ESR-1.${idx + 1}",
                title = title,
                subtitle = "Embedded Foundations • 3 hrs",
                description = "Hands-on bare-metal firmware concepts covering $title.",
                estimatedHours = 3f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Making Embedded Systems — E. White",
                studyMaterialSubtitle = "Chapter ${idx + 1} • Lab Notes"
            )
        }

        topics += listOf(
            TopicEntity(
                id = "esr-2-1",
                roadmapId = "esr-2027",
                stageId = "esr-stage-2",
                orderIndex = 10,
                code = "ESR-2.1",
                title = "UART Serial Drivers & DMA",
                subtitle = "Ring buffers & interrupt-driven TX/RX • 3 hrs",
                description = "Implement non-blocking UART drivers with DMA ring buffers and framing checks.",
                estimatedHours = 3f,
                isCompleted = true,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "STM32 HAL & LL Driver Reference",
                studyMaterialSubtitle = "UART & DMA Application Note"
            ),
            TopicEntity(
                id = "esr-2-2",
                roadmapId = "esr-2027",
                stageId = "esr-stage-2",
                orderIndex = 11,
                code = "ESR-2.2",
                title = "I2C & SPI Protocols",
                subtitle = "Sensor bus timing, pull-ups & CS • 3.5 hrs",
                description = "Interface IMU and barometric sensors over I2C and SPI with logic analyzer verification.",
                estimatedHours = 3.5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "NXP I2C Bus Specification",
                studyMaterialSubtitle = "Timing Diagrams & Sensor App Note"
            ),
            TopicEntity(
                id = "esr-2-3",
                roadmapId = "esr-2027",
                stageId = "esr-stage-2",
                orderIndex = 12,
                code = "ESR-2.3",
                title = "FreeRTOS Task Scheduling Lab",
                subtitle = "Embedded Systems & Robotics • 1 hr hands-on",
                description = "Configure preemptive task priorities, binary semaphores, and inter-task queues in FreeRTOS.",
                estimatedHours = 3f,
                isCompleted = false,
                isBookmarked = true,
                userNotes = "",
                studyMaterialTitle = "Mastering the FreeRTOS Real Time Kernel",
                studyMaterialSubtitle = "Chapters 3–5 • Lab Guide"
            ),
            TopicEntity(
                id = "esr-2-4",
                roadmapId = "esr-2027",
                stageId = "esr-stage-2",
                orderIndex = 13,
                code = "ESR-2.4",
                title = "CAN Bus & Robotics Telemetry",
                subtitle = "Arbitration, frames & motor controllers • 3 hrs",
                description = "Design resilient CAN 2.0B telemetry frames for multi-node robotic actuators.",
                estimatedHours = 3f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "CANopen Robotics Field Guide",
                studyMaterialSubtitle = "Protocol Frames & Bus Termination"
            ),
            TopicEntity(
                id = "esr-2-5",
                roadmapId = "esr-2027",
                stageId = "esr-stage-2",
                orderIndex = 14,
                code = "ESR-2.5",
                title = "PID Control & Sensor Fusion",
                subtitle = "Complementary filter & tuning • 4 hrs",
                description = "Combine accelerometer and gyroscope data with discrete PID loops for stable balancing.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Feedback Systems for Embedded Engineers",
                studyMaterialSubtitle = "PID Tuning Lab Sheet"
            ),
            TopicEntity(
                id = "esr-3-1",
                roadmapId = "esr-2027",
                stageId = "esr-stage-3",
                orderIndex = 20,
                code = "ESR-3.1",
                title = "KiCad Schematic & 4-Layer PCB",
                subtitle = "Power planes, decoupling & DRC • 4 hrs",
                description = "Route a clean 4-layer microcontroller carrier board with USB-C power regulation.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "High-Speed PCB Layout Checklist",
                studyMaterialSubtitle = "KiCad Design Rules Guide"
            ),
            TopicEntity(
                id = "esr-3-2",
                roadmapId = "esr-2027",
                stageId = "esr-stage-3",
                orderIndex = 21,
                code = "ESR-3.2",
                title = "Autonomous Rover Integration",
                subtitle = "ROS 2 bridge & hardware-in-loop • 5 hrs",
                description = "Connect MCU motor nodes to a companion Linux SBC over micro-ROS.",
                estimatedHours = 5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "micro-ROS Architecture Docs",
                studyMaterialSubtitle = "Hardware-in-the-Loop Setup"
            )
        )

        // PPF Topics
        topics += listOf(
            TopicEntity(
                id = "ppf-1-1",
                roadmapId = "ppf-2027",
                stageId = "ppf-stage-1",
                orderIndex = 1,
                code = "PPF-1.1",
                title = "Welfare Economics & Market Failures",
                subtitle = "Externalities, public goods • 3 hrs",
                description = "Evaluate policy interventions when markets underprovide public goods or create externalities.",
                estimatedHours = 3f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Public Economics Primer",
                studyMaterialSubtitle = "Chapters 1–3 • Lecture Notes"
            ),
            TopicEntity(
                id = "ppf-2-1",
                roadmapId = "ppf-2027",
                stageId = "ppf-stage-2",
                orderIndex = 2,
                code = "PPF-2.1",
                title = "Legislative Drafting & Impact Notes",
                subtitle = "Statutory clarity & compliance cost • 3.5 hrs",
                description = "Draft concise statutory clauses and regulatory impact assessments.",
                estimatedHours = 3.5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Legislative Drafting Manual",
                studyMaterialSubtitle = "Model Clauses & Briefs"
            ),
            TopicEntity(
                id = "ppf-3-1",
                roadmapId = "ppf-2027",
                stageId = "ppf-stage-3",
                orderIndex = 3,
                code = "PPF-3.1",
                title = "Randomized Policy Evaluation",
                subtitle = "Difference-in-differences & field data • 4 hrs",
                description = "Design quasi-experimental evaluations to measure real program outcomes.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "J-PAL Impact Evaluation Handbook",
                studyMaterialSubtitle = "Case Study Workbook"
            )
        )

        // UXR Topics
        topics += listOf(
            TopicEntity(
                id = "uxr-1-1",
                roadmapId = "uxr-2027",
                stageId = "uxr-stage-1",
                orderIndex = 1,
                code = "UXR-1.1",
                title = "Contextual Inquiry & Interview Guides",
                subtitle = "Non-leading prompts & recruitment • 3 hrs",
                description = "Craft unbiased discussion guides and run generative discovery interviews.",
                estimatedHours = 3f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Just Enough Research — E. Hall",
                studyMaterialSubtitle = "Chapters 2–4 • Field Guide"
            ),
            TopicEntity(
                id = "uxr-2-1",
                roadmapId = "uxr-2027",
                stageId = "uxr-stage-2",
                orderIndex = 2,
                code = "UXR-2.1",
                title = "Moderated Usability Testing",
                subtitle = "Task scenarios, severity ratings • 3.5 hrs",
                description = "Plan and moderate usability sessions to uncover friction in interactive prototypes.",
                estimatedHours = 3.5f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "Rocket Surgery Made Easy",
                studyMaterialSubtitle = "Usability Test Script Template"
            ),
            TopicEntity(
                id = "uxr-3-1",
                roadmapId = "uxr-2027",
                stageId = "uxr-stage-3",
                orderIndex = 3,
                code = "UXR-3.1",
                title = "Research Synthesis & Stakeholder Deck",
                subtitle = "Affinity mapping & insight framing • 4 hrs",
                description = "Turn raw observations into actionable product recommendations for portfolio reviews.",
                estimatedHours = 4f,
                isCompleted = false,
                isBookmarked = false,
                userNotes = "",
                studyMaterialTitle = "UX Research Portfolio Rubric",
                studyMaterialSubtitle = "Case Study Outline"
            )
        )

        // Subtopics for SAS-2.4 (exact Stitch content) + generic subtopics for other key topics
        val subtopics = mutableListOf(
            SubtopicEntity(
                id = "sub-sas-2-4-1",
                topicId = "sas-2-4",
                orderIndex = 1,
                title = "Revenue vs. Capital Receipts",
                subtitle = "Tax devolution, non-tax revenue, and borrowing limits",
                isCompleted = true
            ),
            SubtopicEntity(
                id = "sub-sas-2-4-2",
                topicId = "sas-2-4",
                orderIndex = 2,
                title = "State Budget Cycle & CAG Audit",
                subtitle = "Demand for grants, appropriation bill, and oversight",
                isCompleted = false
            ),
            SubtopicEntity(
                id = "sub-sas-2-4-3",
                topicId = "sas-2-4",
                orderIndex = 3,
                title = "Finance Commission Grants",
                subtitle = "Horizontal & vertical devolution formulas",
                isCompleted = false
            )
        )

        // Add default subtopics & steps for every other topic so clicking any topic opens rich TopicStudyGuidance!
        val guidanceSteps = mutableListOf(
            GuidanceStepEntity(
                id = "step-sas-2-4-1",
                topicId = "sas-2-4",
                stepNumber = 1,
                title = "Start with constitutional articles",
                description = "Review Articles 202–207 first so budget terminology is grounded in law."
            ),
            GuidanceStepEntity(
                id = "step-sas-2-4-2",
                topicId = "sas-2-4",
                stepNumber = 2,
                title = "Compare a real state budget brief",
                description = "Note the fiscal deficit target as a percentage of GSDP for your home state."
            ),
            GuidanceStepEntity(
                id = "step-sas-2-4-3",
                topicId = "sas-2-4",
                stepNumber = 3,
                title = "Write one timed 200-word answer",
                description = "Explain how Finance Commission grants support local municipal bodies."
            )
        )

        topics.filter { it.id != "sas-2-4" }.forEach { topic ->
            subtopics += listOf(
                SubtopicEntity(
                    id = "sub-${topic.id}-1",
                    topicId = topic.id,
                    orderIndex = 1,
                    title = "Core Foundations of ${topic.title}",
                    subtitle = "Key definitions, principles, and structural concepts",
                    isCompleted = topic.isCompleted
                ),
                SubtopicEntity(
                    id = "sub-${topic.id}-2",
                    topicId = topic.id,
                    orderIndex = 2,
                    title = "Applied Analysis & Examples",
                    subtitle = "Real-world scenarios and implementation patterns",
                    isCompleted = topic.isCompleted
                ),
                SubtopicEntity(
                    id = "sub-${topic.id}-3",
                    topicId = topic.id,
                    orderIndex = 3,
                    title = "Practice Checkpoint & Revision",
                    subtitle = "Self-test questions and summary notes",
                    isCompleted = topic.isCompleted
                )
            )
            guidanceSteps += listOf(
                GuidanceStepEntity(
                    id = "step-${topic.id}-1",
                    topicId = topic.id,
                    stepNumber = 1,
                    title = "Build conceptual clarity",
                    description = "Read the core overview for ${topic.title} and list 3 foundational takeaways."
                ),
                GuidanceStepEntity(
                    id = "step-${topic.id}-2",
                    topicId = topic.id,
                    stepNumber = 2,
                    title = "Work through a practical example",
                    description = "Apply the core concepts to a realistic case study or hands-on exercise."
                ),
                GuidanceStepEntity(
                    id = "step-${topic.id}-3",
                    topicId = topic.id,
                    stepNumber = 3,
                    title = "Summarize from memory",
                    description = "Write a concise revision note below before marking the topic complete."
                )
            )
        }

        val roadmapGuidance = listOf(
            RoadmapGuidanceEntity(
                id = "guid-sas-1",
                roadmapId = "sas-2027",
                title = "Weekly study strategy",
                body = "Split your 10 weekly hours into 60% core syllabus reading, 25% previous-year answer writing, and 15% current affairs notes.",
                iconType = "lightbulb"
            ),
            RoadmapGuidanceEntity(
                id = "guid-sas-2",
                roadmapId = "sas-2027",
                title = "Exam milestone checkpoint",
                body = "Complete Stage 2 before starting full-length Prelims mock tests. Aim for 2 timed essays every Sunday.",
                iconType = "event_note"
            ),
            RoadmapGuidanceEntity(
                id = "guid-esr-1",
                roadmapId = "esr-2027",
                title = "Weekly lab cadence",
                body = "Dedicate 70% of your 12 weekly hours to breadboard prototyping and logic-analyzer debugging, and 30% to datasheet reading.",
                iconType = "lightbulb"
            ),
            RoadmapGuidanceEntity(
                id = "guid-esr-2",
                roadmapId = "esr-2027",
                title = "Hardware portfolio checkpoint",
                body = "Push documented firmware drivers and KiCad schematics to a clean repository at the end of Stage 2.",
                iconType = "event_note"
            ),
            RoadmapGuidanceEntity(
                id = "guid-ppf-1",
                roadmapId = "ppf-2027",
                title = "Weekly study strategy",
                body = "Pair every economic model with a live legislative bill analysis and draft a one-page policy memo each weekend.",
                iconType = "lightbulb"
            ),
            RoadmapGuidanceEntity(
                id = "guid-uxr-1",
                roadmapId = "uxr-2027",
                title = "Weekly research cadence",
                body = "Run 2 mock user interviews every week and practice synthesizing findings into 3 clear product decisions.",
                iconType = "lightbulb"
            )
        )

        val roadmapResources = listOf(
            RoadmapResourceEntity(
                id = "res-sas-1",
                roadmapId = "sas-2027",
                title = "Indian Polity — M. Laxmikanth",
                subtitle = "Core Textbook • Chapters 12–18",
                iconType = "menu_book",
                detailDescription = "Authoritative reference covering parliamentary procedures, state legislatures, and constitutional amendments."
            ),
            RoadmapResourceEntity(
                id = "res-sas-2",
                roadmapId = "sas-2027",
                title = "PRS Legislative Briefs Archive",
                subtitle = "Official Policy Portal • Weekly Digest",
                iconType = "open_in_new",
                detailDescription = "Concise summaries of active bills, state finance acts, and parliamentary standing committee recommendations."
            ),
            RoadmapResourceEntity(
                id = "res-esr-1",
                roadmapId = "esr-2027",
                title = "Making Embedded Systems — E. White",
                subtitle = "Core Textbook • Chapters 4–9",
                iconType = "menu_book",
                detailDescription = "Practical guide to interrupts, DMA pipelines, state machines, and low-power firmware architecture."
            ),
            RoadmapResourceEntity(
                id = "res-esr-2",
                roadmapId = "esr-2027",
                title = "FreeRTOS Kernel Documentation",
                subtitle = "Official Docs • Task & Queue APIs",
                iconType = "open_in_new",
                detailDescription = "Reference manual for real-time task scheduling, mutex priority inheritance, and ISR-safe queues."
            ),
            RoadmapResourceEntity(
                id = "res-ppf-1",
                roadmapId = "ppf-2027",
                title = "Public Policy Analysis — Weimer & Vining",
                subtitle = "Core Textbook • Policy Design",
                iconType = "menu_book",
                detailDescription = "Structured frameworks for analyzing market failures, policy trade-offs, and legislative implementation."
            ),
            RoadmapResourceEntity(
                id = "res-uxr-1",
                roadmapId = "uxr-2027",
                title = "Just Enough Research — Erika Hall",
                subtitle = "Core Handbook • Discovery & Testing",
                iconType = "menu_book",
                detailDescription = "Lean research methods for generative interviews, usability testing, and synthesis."
            )
        )

        val dailyFocusTasks = listOf(
            DailyFocusTaskEntity(
                id = "task-1",
                title = "Constitutional Amendments 42nd & 44th",
                subtitle = "State Administrative Services • 45 min reading",
                durationLabel = "45 min",
                roadmapId = "sas-2027",
                topicId = "sas-2-6",
                isCompleted = false,
                orderIndex = 1
            ),
            DailyFocusTaskEntity(
                id = "task-2",
                title = "FreeRTOS Task Scheduling Lab",
                subtitle = "Embedded Systems & Robotics • 1 hr hands-on",
                durationLabel = "60 min",
                roadmapId = "esr-2027",
                topicId = "esr-2-3",
                isCompleted = false,
                orderIndex = 2
            ),
            DailyFocusTaskEntity(
                id = "task-3",
                title = "Indian Economy: Fiscal Deficit Basics",
                subtitle = "Completed today",
                durationLabel = "Done",
                roadmapId = "sas-2027",
                topicId = "sas-2-2",
                isCompleted = true,
                orderIndex = 3
            )
        )

        val milestones = listOf(
            MilestoneEntity(
                id = "mile-1",
                title = "Indian Economy: Fiscal Deficit",
                subtitle = "State Admin • Topic mastered",
                dateLabel = "Today",
                iconType = "verified",
                createdAt = now
            ),
            MilestoneEntity(
                id = "mile-2",
                title = "District Governance & Local Bodies",
                subtitle = "State Admin • Stage 2",
                dateLabel = "Dec 6",
                iconType = "verified",
                createdAt = now - 86_400_000L * 2
            ),
            MilestoneEntity(
                id = "mile-3",
                title = "Stage 1: Constitutional Foundations",
                subtitle = "6 / 6 topics completed",
                dateLabel = "Dec 2",
                iconType = "workspace_premium",
                createdAt = now - 86_400_000L * 6
            ),
            MilestoneEntity(
                id = "mile-4",
                title = "GPIO & Timer Interrupts Lab",
                subtitle = "Embedded Robotics • Lab passed",
                dateLabel = "Nov 28",
                iconType = "verified",
                createdAt = now - 86_400_000L * 10
            )
        )

        dao.insertRoadmaps(roadmaps)
        dao.insertStages(stages)
        dao.insertTopics(topics)
        dao.insertSubtopics(subtopics)
        dao.insertGuidanceSteps(guidanceSteps)
        dao.insertRoadmapGuidance(roadmapGuidance)
        dao.insertRoadmapResources(roadmapResources)
        dao.insertDailyFocusTasks(dailyFocusTasks)
        dao.insertMilestones(milestones)
    }
}
