package com.example.data

enum class EcosystemRole(
    val shortLabel: String,
    val fullTitle: String,
    val badgeText: String
) {
    SCHOOL_PORTAL("School Portal", "School Portal Web Dashboard", "ERP"),
    SUPER_ADMIN("Super Admin", "Super Admin Multi-Tenant Panel", "SAAS"),
    PARENT_STUDENT("Parent App", "Parent & Student App (13 Modules)", "13"),
    STAFF_ADMIN("Staff App", "Staff & Admin App (16 Modules)", "16"),
    DRIVER_GPS("Driver GPS", "Driver App Live GPS Tracking", "LIVE"),
    BIOMETRIC_EXE("Biometric EXE", "Biometric Agent (Windows .EXE)", "EXE"),
}

enum class ErpModule(val label: String) {
    DASHBOARD("Dashboard"),
    STUDENTS("Students"),
    ACADEMICS("Academics & Exams"),
    ATTENDANCE("Attendance"),
    FEES("Fee Collection"),
    COMMUNICATION("Communication Hub"),
    INVENTORY("Inventory & Assets"),
    HR_PAYROLL("HR & Payroll"),
    LIBRARY("Library Management"),
    TRANSPORT("Transport Management"),
    HOSTEL("Hostel Management"),
    LMS("LMS & Online Classes"),
    REPORTS("Certificates & Reports"),
    SETTINGS("Settings"),
}

enum class StudentLifecycleStage(val label: String) {
    ADMISSION("Admission"),
    ACTIVE("Active"),
    PROMOTED("Promoted"),
    ALUMNI("Alumni"),
}

enum class AttendanceStatus(val label: String, val code: String) {
    PRESENT("Present", "P"),
    ABSENT("Absent", "A"),
    LATE("Late", "L"),
    EXCUSED("Excused", "E"),
}

enum class PaymentMethod(val label: String) {
    UPI("UPI (GPay / PhonePe / Paytm)"),
    CARD("Credit / Debit Card"),
    NET_BANKING("Net Banking"),
    WALLET("Digital Wallet"),
}

enum class FeeStatus(val label: String) {
    PAID("Paid"),
    PARTIAL("Partial"),
    PENDING("Pending"),
    OVERDUE("Overdue"),
}

enum class SchoolPlan(val label: String, val monthlyInr: Int, val maxStudentsLabel: String) {
    STARTER("Starter", 14999, "Up to 500"),
    GROWTH("Growth", 29999, "Up to 2,000"),
    ENTERPRISE("Enterprise", 59999, "Unlimited"),
}

enum class CommChannel(val label: String) {
    SMS("SMS"),
    EMAIL("Email"),
    PUSH("Push"),
    CHAT("In-App Chat"),
}

enum class LmsItemType(val label: String) {
    MATERIAL("Study Material"),
    ASSIGNMENT("Assignment"),
    ONLINE_TEST("Online Test"),
}

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String,
    val isRtl: Boolean = false
)

val SUPPORTED_LANGUAGES = listOf(
    LanguageOption("en", "English (India)", "English"),
    LanguageOption("hi", "Hindi", "हिन्दी"),
    LanguageOption("mr", "Marathi", "मराठी"),
    LanguageOption("gu", "Gujarati", "ગુજરાતી"),
    LanguageOption("ta", "Tamil", "தமிழ்"),
    LanguageOption("te", "Telugu", "తెలుగు"),
    LanguageOption("kn", "Kannada", "ಕನ್ನಡ"),
    LanguageOption("ml", "Malayalam", "മലയാളം"),
    LanguageOption("bn", "Bengali", "বাংলা"),
    LanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ"),
    LanguageOption("or", "Odia", "ଓଡ଼ିଆ"),
    LanguageOption("as", "Assamese", "অসমীয়া"),
    LanguageOption("ur", "Urdu (RTL)", "اردو", isRtl = true),
    LanguageOption("ar", "Arabic (RTL)", "العربية", isRtl = true),
    LanguageOption("he", "Hebrew (RTL)", "עברית", isRtl = true),
    LanguageOption("fa", "Persian (RTL)", "فارسی", isRtl = true),
    LanguageOption("es", "Spanish", "Español"),
    LanguageOption("fr", "French", "Français"),
    LanguageOption("de", "German", "Deutsch"),
    LanguageOption("ja", "Japanese", "日本語"),
    LanguageOption("zh", "Chinese", "中文"),
    LanguageOption("sw", "Swahili", "Kiswahili"),
)

val RBAC_ROLES = listOf(
    "School Owner",
    "Super Admin (Full SaaS)",
    "School Principal",
    "Accountant / Fee Clerk",
    "Class Teacher",
    "Transport Manager",
    "Librarian",
    "Hostel Warden",
    "Receptionist / Clerk",
)

val STAFF_ASSIGNABLE_ROLES = RBAC_ROLES.filter { it != "School Owner" && it != "Super Admin (Full SaaS)" }

fun isOwnerRole(role: String): Boolean =
    role == "School Owner" || role == "Super Admin (Full SaaS)"

fun allowedModulesForRole(role: String): Set<ErpModule> = when (role) {
    "School Owner", "Super Admin (Full SaaS)" -> ErpModule.entries.toSet()
    "School Principal" -> ErpModule.entries.toSet()
    "Accountant / Fee Clerk" -> setOf(
        ErpModule.DASHBOARD, ErpModule.STUDENTS, ErpModule.FEES,
        ErpModule.HR_PAYROLL, ErpModule.REPORTS, ErpModule.SETTINGS
    )
    "Class Teacher" -> setOf(
        ErpModule.DASHBOARD, ErpModule.STUDENTS, ErpModule.ACADEMICS,
        ErpModule.ATTENDANCE, ErpModule.COMMUNICATION, ErpModule.LMS, ErpModule.SETTINGS
    )
    "Transport Manager" -> setOf(
        ErpModule.DASHBOARD, ErpModule.TRANSPORT, ErpModule.COMMUNICATION, ErpModule.SETTINGS
    )
    "Librarian" -> setOf(
        ErpModule.DASHBOARD, ErpModule.LIBRARY, ErpModule.STUDENTS, ErpModule.SETTINGS
    )
    "Hostel Warden" -> setOf(
        ErpModule.DASHBOARD, ErpModule.HOSTEL, ErpModule.ATTENDANCE,
        ErpModule.COMMUNICATION, ErpModule.SETTINGS
    )
    "Receptionist / Clerk" -> setOf(
        ErpModule.DASHBOARD, ErpModule.STUDENTS, ErpModule.ATTENDANCE,
        ErpModule.COMMUNICATION, ErpModule.INVENTORY, ErpModule.SETTINGS
    )
    else -> ErpModule.entries.toSet()
}

fun defaultModulesCsvForRole(role: String): String =
    allowedModulesForRole(role)
        .filter { it != ErpModule.SETTINGS }
        .joinToString(",") { it.label }
