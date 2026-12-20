package com.example.data

import com.example.core.currentDateIso

object SampleDataSeeder {
    fun schools() = listOf(
        SchoolTenantEntity(
            code = "SCH-DL-001", name = "Delhi Public International", city = "New Delhi",
            board = "CBSE", plan = "Enterprise", monthlyFeeInr = 59999, studentsCount = 1280,
            staffCount = 92, status = "Active", billingStatus = "Paid", renewalDate = "31 Mar 2026"
        ),
        SchoolTenantEntity(
            code = "SCH-MH-002", name = "Vidya Bharti Academy", city = "Pune",
            board = "CBSE", plan = "Growth", monthlyFeeInr = 29999, studentsCount = 860,
            staffCount = 61, status = "Active", aiEnabled = true, lmsEnabled = true,
            billingStatus = "Paid", renewalDate = "15 Apr 2026"
        ),
        SchoolTenantEntity(
            code = "SCH-KA-003", name = "St. Xavier's Global School", city = "Bengaluru",
            board = "ICSE", plan = "Enterprise", monthlyFeeInr = 59999, studentsCount = 1540,
            staffCount = 114, status = "Active", billingStatus = "Paid", renewalDate = "28 Feb 2026"
        ),
        SchoolTenantEntity(
            code = "SCH-RJ-004", name = "Sunrise Heritage School", city = "Jaipur",
            board = "RBSE / CBSE", plan = "Starter", monthlyFeeInr = 14999, studentsCount = 410,
            staffCount = 31, status = "Trial", aiEnabled = true, gpsEnabled = false,
            billingStatus = "Pending", renewalDate = "05 Jan 2026"
        ),
        SchoolTenantEntity(
            code = "SCH-TN-005", name = "Kendriya Model School", city = "Chennai",
            board = "CBSE", plan = "Growth", monthlyFeeInr = 29999, studentsCount = 975,
            staffCount = 72, status = "Active", billingStatus = "Paid", renewalDate = "30 Jun 2026"
        ),
    )

    fun students() = listOf(
        StudentEntity(1, "ADM-2025-101", "Aarav Sharma", "Class 10", "A", 1, "Rajesh Sharma", "+91 98110 23456", "Active", 96, 0, "Ashoka", "R-01", "B+"),
        StudentEntity(2, "ADM-2025-102", "Ananya Verma", "Class 10", "A", 2, "Sandeep Verma", "+91 98201 44512", "Active", 94, 18500, "Tagore", "R-02", "O+"),
        StudentEntity(3, "ADM-2025-103", "Vivaan Patel", "Class 9", "B", 7, "Hitesh Patel", "+91 98980 11234", "Active", 89, 24000, "Raman", "R-01", "A+"),
        StudentEntity(4, "ADM-2025-104", "Diya Iyer", "Class 12", "A", 4, "Subramanian Iyer", "+91 98401 77890", "Active", 98, 0, "Aryabhata", "R-03", "AB+"),
        StudentEntity(5, "ADM-2025-105", "Kabir Nair", "Class 8", "C", 12, "Arun Nair", "+91 98450 55678", "Active", 82, 12000, "Ashoka", "R-02", "O-"),
        StudentEntity(6, "ADM-2025-106", "Meera Reddy", "Class 11", "B", 9, "Kiran Reddy", "+91 98480 99012", "Active", 93, 0, "Tagore", "R-03", "A-"),
        StudentEntity(7, "ADM-2025-107", "Rohan Kulkarni", "Class 7", "A", 15, "Prakash Kulkarni", "+91 98220 33445", "Admission", 100, 32000, "Raman", "R-01", "B+"),
        StudentEntity(8, "ADM-2025-108", "Ishita Sengupta", "Class 6", "B", 3, "Debashish Sengupta", "+91 98300 66789", "Admission", 95, 16500, "Aryabhata", "R-02", "O+"),
        StudentEntity(9, "ADM-2024-088", "Arjun Malhotra", "Class 10", "B", 11, "Vikram Malhotra", "+91 98100 88776", "Promoted", 91, 0, "Ashoka", "R-01", "A+"),
        StudentEntity(10, "ADM-2024-074", "Sneha Joshi", "Class 9", "A", 5, "Mahesh Joshi", "+91 98260 44321", "Promoted", 97, 8500, "Tagore", "R-03", "B-"),
        StudentEntity(11, "ADM-2021-012", "Siddharth Mehta", "Batch 2024", "Sci", 1, "Nitin Mehta", "+91 98210 12309", "Alumni", 94, 0, "Raman", "Self", "O+"),
        StudentEntity(12, "ADM-2021-029", "Priya Choudhary", "Batch 2024", "Com", 6, "Ramesh Choudhary", "+91 98290 54321", "Alumni", 92, 0, "Aryabhata", "Self", "A+"),
    )

    fun attendance() = listOf(
        AttendanceRecordEntity(studentId = 1, studentName = "Aarav Sharma", className = "Class 10-A", date = currentDateIso(), status = "Present", source = "Biometric X-Face", punchTime = "07:52 AM"),
        AttendanceRecordEntity(studentId = 2, studentName = "Ananya Verma", className = "Class 10-A", date = currentDateIso(), status = "Present", source = "Biometric X-Face", punchTime = "07:55 AM"),
        AttendanceRecordEntity(studentId = 3, studentName = "Vivaan Patel", className = "Class 9-B", date = currentDateIso(), status = "Late", source = "AIMS Sync", punchTime = "08:19 AM"),
        AttendanceRecordEntity(studentId = 4, studentName = "Diya Iyer", className = "Class 12-A", date = currentDateIso(), status = "Present", source = "Biometric X-Face", punchTime = "07:48 AM"),
        AttendanceRecordEntity(studentId = 5, studentName = "Kabir Nair", className = "Class 8-C", date = currentDateIso(), status = "Absent", source = "Manual Override", punchTime = "--"),
        AttendanceRecordEntity(studentId = 6, studentName = "Meera Reddy", className = "Class 11-B", date = currentDateIso(), status = "Present", source = "Fingerprint Gate-2", punchTime = "07:59 AM"),
        AttendanceRecordEntity(studentId = 7, studentName = "Rohan Kulkarni", className = "Class 7-A", date = currentDateIso(), status = "Present", source = "Biometric X-Face", punchTime = "08:01 AM"),
        AttendanceRecordEntity(studentId = 8, studentName = "Ishita Sengupta", className = "Class 6-B", date = currentDateIso(), status = "Excused", source = "Parent App Leave", punchTime = "--"),
        AttendanceRecordEntity(studentId = 9, studentName = "Arjun Malhotra", className = "Class 10-B", date = currentDateIso(), status = "Present", source = "AIMS Sync", punchTime = "07:54 AM"),
        AttendanceRecordEntity(studentId = 10, studentName = "Sneha Joshi", className = "Class 9-A", date = currentDateIso(), status = "Present", source = "Biometric X-Face", punchTime = "07:50 AM"),
    )

    fun invoices() = listOf(
        // Base historical/collected invoices so total matches realistic Indian school scale ₹55,34,760+
        FeeInvoiceEntity(invoiceNo = "INV-25-0901", studentId = 1, studentName = "Consolidated Q1–Q3 Tuition", className = "All Classes", title = "Term Fee Batch (255 Students)", amountInr = 5447260, paidInr = 5447260, dueDate = "10 Oct 2025", status = "Paid", paymentMethod = "UPI / Bank", receiptNo = "RCP-2025-8801", paidAt = "10 Oct 2025"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1001", studentId = 1, studentName = "Aarav Sharma", className = "Class 10-A", title = "Q4 Tuition & Lab Fee", amountInr = 28500, paidInr = 28500, dueDate = "15 Dec 2025", status = "Paid", paymentMethod = "UPI (GPay / PhonePe / Paytm)", receiptNo = "RCP-2025-9142", paidAt = "12 Dec 2025"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1002", studentId = 2, studentName = "Ananya Verma", className = "Class 10-A", title = "Q4 Tuition & Transport", amountInr = 28500, paidInr = 10000, dueDate = "20 Dec 2025", status = "Partial", paymentMethod = "Credit / Debit Card", receiptNo = "RCP-2025-9160", paidAt = "14 Dec 2025"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1003", studentId = 3, studentName = "Vivaan Patel", className = "Class 9-B", title = "Q4 Tuition Fee", amountInr = 24000, paidInr = 0, dueDate = "10 Dec 2025", status = "Overdue"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1004", studentId = 4, studentName = "Diya Iyer", className = "Class 12-A", title = "CBSE Board & Lab Fee", amountInr = 34000, paidInr = 34000, dueDate = "05 Dec 2025", status = "Paid", paymentMethod = "Net Banking", receiptNo = "RCP-2025-9122", paidAt = "04 Dec 2025"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1005", studentId = 5, studentName = "Kabir Nair", className = "Class 8-C", title = "Transport & Activity Fee", amountInr = 12000, paidInr = 0, dueDate = "25 Dec 2025", status = "Pending"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1006", studentId = 7, studentName = "Rohan Kulkarni", className = "Class 7-A", title = "New Admission & Kit Fee", amountInr = 32000, paidInr = 0, dueDate = "28 Dec 2025", status = "Pending"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1007", studentId = 8, studentName = "Ishita Sengupta", className = "Class 6-B", title = "Admission Term Fee", amountInr = 16500, paidInr = 0, dueDate = "30 Dec 2025", status = "Pending"),
        FeeInvoiceEntity(invoiceNo = "INV-25-1008", studentId = 6, studentName = "Meera Reddy", className = "Class 11-B", title = "Science Lab & Library", amountInr = 15000, paidInr = 15000, dueDate = "08 Dec 2025", status = "Paid", paymentMethod = "Digital Wallet", receiptNo = "RCP-2025-9131", paidAt = "07 Dec 2025"),
    )

    fun exams() = listOf(
        ExamResultEntity(studentName = "Aarav Sharma", className = "Class 10-A", subject = "Mathematics", marks = 94, maxMarks = 100, grade = "A1", term = "Term 1 CBSE"),
        ExamResultEntity(studentName = "Aarav Sharma", className = "Class 10-A", subject = "Science", marks = 89, maxMarks = 100, grade = "A2", term = "Term 1 CBSE"),
        ExamResultEntity(studentName = "Ananya Verma", className = "Class 10-A", subject = "Mathematics", marks = 84, maxMarks = 100, grade = "A2", term = "Term 1 CBSE"),
        ExamResultEntity(studentName = "Diya Iyer", className = "Class 12-A", subject = "Physics", marks = 96, maxMarks = 100, grade = "A1", term = "Pre-Board 1"),
        ExamResultEntity(studentName = "Vivaan Patel", className = "Class 9-B", subject = "English", marks = 78, maxMarks = 100, grade = "B1", term = "Term 1 CBSE"),
        ExamResultEntity(studentName = "Meera Reddy", className = "Class 11-B", subject = "Chemistry", marks = 88, maxMarks = 100, grade = "A2", term = "Half Yearly"),
        ExamResultEntity(studentName = "Kabir Nair", className = "Class 8-C", subject = "Social Studies", marks = 71, maxMarks = 100, grade = "B1", term = "Term 1 CBSE"),
    )

    fun timetable() = listOf(
        TimetableSlotEntity(day = "Monday", period = 1, timeRange = "08:15 – 09:00", className = "Class 10-A", subject = "Mathematics", teacher = "Dr. Rajesh Nair", room = "R-201"),
        TimetableSlotEntity(day = "Monday", period = 2, timeRange = "09:00 – 09:45", className = "Class 10-A", subject = "Science (Physics)", teacher = "Sunita Deshmukh", room = "Lab-1"),
        TimetableSlotEntity(day = "Monday", period = 3, timeRange = "10:00 – 10:45", className = "Class 10-A", subject = "English Core", teacher = "Kavita Menon", room = "R-201"),
        TimetableSlotEntity(day = "Tuesday", period = 1, timeRange = "08:15 – 09:00", className = "Class 12-A", subject = "Physics", teacher = "Sunita Deshmukh", room = "Lab-2"),
        TimetableSlotEntity(day = "Tuesday", period = 2, timeRange = "09:00 – 09:45", className = "Class 9-B", subject = "Computer Science", teacher = "Aman Gupta", room = "Comp-Lab"),
        TimetableSlotEntity(day = "Wednesday", period = 1, timeRange = "08:15 – 09:00", className = "Class 11-B", subject = "Chemistry", teacher = "Dr. Neha Kapoor", room = "Chem-Lab"),
        TimetableSlotEntity(day = "Thursday", period = 1, timeRange = "08:15 – 09:00", className = "Class 8-C", subject = "Hindi", teacher = "Rakesh Tiwari", room = "R-108"),
        TimetableSlotEntity(day = "Friday", period = 1, timeRange = "08:15 – 09:00", className = "Class 10-A", subject = "Artificial Intelligence", teacher = "Aman Gupta", room = "AI-Lab"),
    )

    fun communications() = listOf(
        CommunicationEntity(channel = "SMS", recipientGroup = "Parents • Defaulters (18)", title = "Q4 Fee Due Reminder", body = "Dear Parent, kindly clear Q4 tuition dues before 25 Dec via EduSphere UPI link to avoid late charges.", sentAt = "Today, 09:15 AM", deliveryCount = 18, status = "Delivered"),
        CommunicationEntity(channel = "Push", recipientGroup = "All Parents & Students", title = "Winter Break Circular 2025", body = "School will remain closed for winter vacation from 28 Dec to 05 Jan. Online holiday assignments are live on LMS.", sentAt = "Yesterday, 04:20 PM", deliveryCount = 255, status = "Delivered"),
        CommunicationEntity(channel = "Email", recipientGroup = "Class 10 & 12 Parents", title = "CBSE Pre-Board Date Sheet", body = "Attached is the finalized Pre-Board examination schedule along with practical lab timings and reporting guidelines.", sentAt = "17 Dec, 11:00 AM", deliveryCount = 84, status = "Opened 92%"),
        CommunicationEntity(channel = "In-App Chat", recipientGroup = "Class 10-A Parents Group", title = "PTM Slot Confirmation", body = "Hi everyone, Saturday PTM runs from 9:00 AM to 12:30 PM in Room 201. Please reply with your preferred 15-min slot.", sentAt = "Today, 10:05 AM", deliveryCount = 38, status = "Active"),
    )

    fun inventory() = listOf(
        InventoryItemEntity(skuBarcode = "EDU-LAB-1042", name = "Compound Microscopes", category = "Science Lab", quantity = 24, minStock = 10, unitPriceInr = 8500, condition = "Good", lastMaintenance = "12 Nov 2025"),
        InventoryItemEntity(skuBarcode = "EDU-IT-2088", name = "Dell OptiPlex Lab PCs", category = "IT & Computers", quantity = 36, minStock = 30, unitPriceInr = 42000, condition = "Good", lastMaintenance = "05 Dec 2025"),
        InventoryItemEntity(skuBarcode = "EDU-PRT-3011", name = "A4 Copier Paper (Reams)", category = "Stationery", quantity = 14, minStock = 25, unitPriceInr = 320, condition = "Low Stock", lastMaintenance = "N/A"),
        InventoryItemEntity(skuBarcode = "EDU-SPT-4090", name = "Cricket & Football Kits", category = "Sports", quantity = 9, minStock = 12, unitPriceInr = 6200, condition = "Low Stock", lastMaintenance = "01 Oct 2025"),
        InventoryItemEntity(skuBarcode = "EDU-SMT-5112", name = "Smart Interactive Panels 75\"", category = "Smart Class", quantity = 18, minStock = 15, unitPriceInr = 115000, condition = "Excellent", lastMaintenance = "20 Nov 2025"),
    )

    fun staff() = listOf(
        StaffMemberEntity(empCode = "EMP-001", name = "Dr. Rajesh Nair", role = "Principal", department = "Administration", salaryInr = 125000, leaveBalance = 14, leaveStatus = "None", payrollStatus = "Paid", phone = "+91 98111 00101"),
        StaffMemberEntity(empCode = "EMP-014", name = "Sunita Deshmukh", role = "PGT Physics", department = "Science", salaryInr = 68000, leaveBalance = 9, leaveStatus = "Pending (2d)", payrollStatus = "Pending", phone = "+91 98111 00214"),
        StaffMemberEntity(empCode = "EMP-022", name = "Aman Gupta", role = "AI & CS Lead", department = "Computer Sci", salaryInr = 74000, leaveBalance = 11, leaveStatus = "None", payrollStatus = "Paid", phone = "+91 98111 00322"),
        StaffMemberEntity(empCode = "EMP-031", name = "Kavita Menon", role = "TGT English", department = "Languages", salaryInr = 52000, leaveBalance = 6, leaveStatus = "Pending (1d)", payrollStatus = "Pending", phone = "+91 98111 00431"),
        StaffMemberEntity(empCode = "EMP-045", name = "Dr. Neha Kapoor", role = "PGT Chemistry", department = "Science", salaryInr = 66500, leaveBalance = 12, leaveStatus = "Approved", payrollStatus = "Paid", phone = "+91 98111 00545"),
        StaffMemberEntity(empCode = "EMP-062", name = "Rakesh Tiwari", role = "Accountant", department = "Finance", salaryInr = 48000, leaveBalance = 8, leaveStatus = "None", payrollStatus = "Pending", phone = "+91 98111 00662"),
    )

    fun books() = listOf(
        LibraryBookEntity(isbn = "978-81-7450-634-4", title = "NCERT Mathematics Class 10", author = "NCERT Board", category = "Textbook", totalCopies = 45, issuedCopies = 38, lastIssuedTo = "Aarav Sharma", dueDate = "28 Dec 2025", fineInr = 0),
        LibraryBookEntity(isbn = "978-93-5260-482-1", title = "Concepts of Physics Vol. 1", author = "H.C. Verma", category = "Reference", totalCopies = 22, issuedCopies = 19, lastIssuedTo = "Diya Iyer", dueDate = "15 Dec 2025", fineInr = 50),
        LibraryBookEntity(isbn = "978-81-7371-146-6", title = "Wings of Fire", author = "A.P.J. Abdul Kalam", category = "Biography", totalCopies = 15, issuedCopies = 7, lastIssuedTo = "Kabir Nair", dueDate = "30 Dec 2025", fineInr = 0),
        LibraryBookEntity(isbn = "978-0-14-342412-3", title = "Malgudi Days", author = "R.K. Narayan", category = "Literature", totalCopies = 12, issuedCopies = 4, lastIssuedTo = "Sneha Joshi", dueDate = "29 Dec 2025", fineInr = 0),
        LibraryBookEntity(isbn = "978-81-219-2437-5", title = "Modern Indian History", author = "Bipan Chandra", category = "Humanities", totalCopies = 18, issuedCopies = 11, lastIssuedTo = "Meera Reddy", dueDate = "12 Dec 2025", fineInr = 80),
    )

    fun routes() = listOf(
        TransportRouteEntity(
            routeCode = "R-01", routeName = "Sector 15 • Ring Road Express", busNo = "DL-01-PB-4821",
            driverName = "Mahesh Yadav", driverPhone = "+91 98104 22119",
            stopsCsv = "Depot,Sector 15 Metro,Green Park,Main Market,EduSphere Campus",
            currentStopIdx = 2, etaMinutes = 5, speedKmh = 34, gpsProgress = 0.62f,
            safetyAlert = "Normal • Seat belts verified", studentsCount = 38
        ),
        TransportRouteEntity(
            routeCode = "R-02", routeName = "Vasant Kunj • South Campus", busNo = "DL-01-PB-5092",
            driverName = "Suresh Kumar", driverPhone = "+91 98104 66741",
            stopsCsv = "Vasant Vihar,Nelson Mandela Rd,Munirka,Campus Gate 2",
            currentStopIdx = 1, etaMinutes = 12, speedKmh = 28, gpsProgress = 0.38f,
            safetyAlert = "Moderate Traffic near Munirka", studentsCount = 42
        ),
        TransportRouteEntity(
            routeCode = "R-03", routeName = "Dwarka Sec 10 • West Line", busNo = "DL-01-PB-6114",
            driverName = "Harpreet Singh", driverPhone = "+91 98104 88320",
            stopsCsv = "Dwarka Sec 10,Palam Flyover,Dhaula Kuan,EduSphere Campus",
            currentStopIdx = 3, etaMinutes = 3, speedKmh = 22, gpsProgress = 0.85f,
            safetyAlert = "Approaching Campus Gate 1", studentsCount = 34
        ),
    )

    fun hostelRooms() = listOf(
        HostelRoomEntity(blockName = "Aryabhata Boys", roomNo = "A-101", capacity = 4, occupied = 3, occupantsCsv = "Aarav S., Vivaan P., Arjun M.", feePerTermInr = 42000, warden = "Mr. Vivek Sinha"),
        HostelRoomEntity(blockName = "Aryabhata Boys", roomNo = "A-102", capacity = 4, occupied = 4, occupantsCsv = "Rohan K., Kabir N., Dev R., Yash T.", feePerTermInr = 42000, warden = "Mr. Vivek Sinha"),
        HostelRoomEntity(blockName = "Kalpana Girls", roomNo = "K-201", capacity = 3, occupied = 2, occupantsCsv = "Diya I., Meera R.", feePerTermInr = 46000, warden = "Mrs. Pooja Bhatt"),
        HostelRoomEntity(blockName = "Kalpana Girls", roomNo = "K-202", capacity = 3, occupied = 1, occupantsCsv = "Ishita S.", feePerTermInr = 46000, warden = "Mrs. Pooja Bhatt"),
    )

    fun lmsItems() = listOf(
        LmsItemEntity(code = "LMS-401", title = "Trigonometry Identities Revision Deck", className = "Class 10-A", subject = "Mathematics", teacher = "Dr. Rajesh Nair", type = "Study Material", dueDate = "Self-paced", submissionsCount = 34, totalStudents = 38, status = "Published"),
        LmsItemEntity(code = "LMS-402", title = "Newton's Laws Lab Worksheet", className = "Class 9-B", subject = "Physics", teacher = "Sunita Deshmukh", type = "Assignment", dueDate = "24 Dec 2025", submissionsCount = 26, totalStudents = 40, status = "Open"),
        LmsItemEntity(code = "LMS-403", title = "CBSE Mock Test: Organic Chemistry", className = "Class 12-A", subject = "Chemistry", teacher = "Dr. Neha Kapoor", type = "Online Test", dueDate = "26 Dec 2025", submissionsCount = 19, totalStudents = 32, status = "Live Now"),
        LmsItemEntity(code = "LMS-404", title = "Python Basics & Loops Project", className = "Class 11-B", subject = "Computer Sci", teacher = "Aman Gupta", type = "Assignment", dueDate = "29 Dec 2025", submissionsCount = 14, totalStudents = 30, status = "Open"),
    )

    fun biometricLogs() = listOf(
        BiometricLogEntity(deviceName = "Gate-1 X-Face Pro", deviceType = "X-Face", personName = "Aarav Sharma", personRole = "Student • 10-A", punchType = "IN", timestamp = "07:52:14 AM", syncStatus = "Synced"),
        BiometricLogEntity(deviceName = "Gate-1 X-Face Pro", deviceType = "X-Face", personName = "Diya Iyer", personRole = "Student • 12-A", punchType = "IN", timestamp = "07:48:03 AM", syncStatus = "Synced"),
        BiometricLogEntity(deviceName = "Staff AIMS Terminal", deviceType = "AIMS", personName = "Sunita Deshmukh", personRole = "PGT Physics", punchType = "IN", timestamp = "07:40:22 AM", syncStatus = "Queued"),
        BiometricLogEntity(deviceName = "Gate-2 Fingerprint", deviceType = "Fingerprint", personName = "Kabir Nair", personRole = "Student • 8-C", punchType = "IN", timestamp = "08:04:51 AM", syncStatus = "Queued"),
        BiometricLogEntity(deviceName = "Hostel Block-A Face", deviceType = "X-Face", personName = "Rohan Kulkarni", personRole = "Hostel Student", punchType = "IN", timestamp = "07:58:10 AM", syncStatus = "Queued"),
    )

    fun activities(): List<ActivityEventEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            ActivityEventEntity(category = "Admission", title = "New student admission", subtitle = "Rohan Kulkarni enrolled in Class 7-A (ADM-2025-107)", timeLabel = "12m ago", colorKey = "indigo", createdAt = now - 720_000),
            ActivityEventEntity(category = "Fees", title = "Fee received via UPI", subtitle = "Aarav Sharma • ₹28,500 (Receipt RCP-2025-9142)", timeLabel = "34m ago", colorKey = "emerald", createdAt = now - 2_040_000),
            ActivityEventEntity(category = "Attendance", title = "Biometric X-Face synced", subtitle = "Gate-1 pushed 90 morning check-ins • 3 queued offline", timeLabel = "1h ago", colorKey = "teal", createdAt = now - 3_600_000),
            ActivityEventEntity(category = "Exams", title = "CBSE Term 1 results published", subtitle = "Class 10-A & 12-A report cards ready for download", timeLabel = "2h ago", colorKey = "purple", createdAt = now - 7_200_000),
            ActivityEventEntity(category = "Transport", title = "Transport route updated", subtitle = "Bus DL-01-PB-4821 (R-01) • ETA 5 min to Campus", timeLabel = "3h ago", colorKey = "amber", createdAt = now - 10_800_000),
        )
    }
}

private val hostelCheck = Unit
