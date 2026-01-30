package com.example.neighbournet.navigation

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Profile : Screen("profile")
    object Search : Screen("search")
    object Announcements : Screen("announcements")
    object Sos : Screen("sos")
    object SosSent : Screen("sos_sent")

    // Skill Swap
    object SkillSwap : Screen("skill_swap")
    object SkillRequest : Screen("skill_request")

    // Item Sharing
    object ShareItems : Screen("share_items")
    object BorrowItem : Screen("borrow_item/{itemId}") {
        fun createRoute(itemId: Int) = "borrow_item/$itemId"
    }
    object ItemDetails : Screen("item_details/{itemId}") {
        fun createRoute(itemId: Int) = "item_details/$itemId"
    }

    // Chat
    object PrivateChat : Screen("private_chat/{receiverId}") {
        fun createRoute(receiverId: Int) = "private_chat/$receiverId"
    }

    // Help
    object RequestHelp : Screen("request_help")
    object HelpDetails : Screen("help_details/{requestId}") {
        fun createRoute(requestId: Int) = "help_details/$requestId"
    }

    // Events
    object Events : Screen("events")
    object CreateEvent : Screen("create_event")
    object EventDetails : Screen("event_details/{eventId}") {
        fun createRoute(eventId: Int) = "event_details/$eventId"
    }

    // Visitors
    object VisitorManagement : Screen("visitor_management")
    object VisitorDetails : Screen("visitor_details")

    // Payments
    object MaintenancePayments : Screen("maintenance_payments")
    object PaymentHistory : Screen("payment_history")

    // Amenities
    object BookAmenities : Screen("book_amenities")
    object MyBookings : Screen("my_bookings")
    object AmenityBooking : Screen("amenity_booking/{amenityName}") {
        fun createRoute(amenityName: String) = "amenity_booking/$amenityName"
    }

    // Complaints
    object TrackComplaints : Screen("track_complaints")
    object RegisterComplaint : Screen("register_complaint")
    object ComplaintDetails : Screen("complaint_details/{complaintId}") {
        fun createRoute(complaintId: String) = "complaint_details/$complaintId"
    }

    // Polls
    object ActivePolls : Screen("active_polls")
    object CreatePoll : Screen("create_poll")

    //This is for the chat screen, which is not fully implemented yet
    object Chat : Screen("chat")

}
