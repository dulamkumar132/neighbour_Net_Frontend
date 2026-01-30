package com.example.neighbournet.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// --- Data classes ---

data class LoginRequest(
    @SerializedName("mobile_number")
    val mobileNumber: String,
    val password: String
)

data class LoginResponse(
    val status: String,
    @SerializedName("user_id")
    val userId: String?,
    val name: String?,
    val message: String?
)

data class RegisterRequest(
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("mobile_number")
    val mobileNumber: String,
    val email: String,
    @SerializedName("flat_number")
    val flatNumber: String,
    val password: String
)

data class RegisterResponse(
    val status: String,
    val message: String
)

data class AddSkillRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("skill_name")
    val skillName: String,
    val description: String
)

data class AddSkillResponse(
    val status: String,
    val message: String?
)

data class SkillRequestRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("skill_name")
    val skillName: String,
    val description: String
)

data class SkillRequestResponse(
    val status: String,
    val message: String?
)

data class SendMessageRequest(
    @SerializedName("sender_id")
    val senderId: Int,
    @SerializedName("receiver_id")
    val receiverId: Int,
    val message: String
)

data class SendMessageResponse(
    val status: String
)

data class GetChatHistoryRequest(
    @SerializedName("user1_id")
    val user1Id: Int,
    @SerializedName("user2_id")
    val user2Id: Int
)

data class ChatMessage(
    @SerializedName("sender_id")
    val senderId: Int,
    val message: String,
    @SerializedName("created_at")
    val createdAt: String
)

data class GetChatHistoryResponse(
    val status: String,
    val messages: List<ChatMessage>
)

data class ShareItemRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("item_name")
    val itemName: String
)

data class ShareItemResponse(
    val status: String
)

data class SharedItem(
    val id: Int,
    @SerializedName("item_name")
    val name: String,
    @SerializedName("is_available")
    val isAvailable: Boolean
)

data class GetItemsResponse(
    val status: String,
    val items: List<SharedItem>
)

data class ItemDetails(
    val id: Int,
    @SerializedName("item_name")
    val name: String,
    @SerializedName("owner_name")
    val ownerName: String
)

data class GetItemDetailsResponse(
    val status: String,
    val item: ItemDetails?
)

data class BorrowRequest(
    @SerializedName("item_id")
    val itemId: Int,
    @SerializedName("borrower_id")
    val borrowerId: Int,
    val message: String
)

data class BorrowResponse(
    val status: String,
    val message: String?
)

data class BookAmenityRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("amenity_type")
    val amenityType: String,
    @SerializedName("booking_date")
    val bookingDate: String,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("end_time")
    val endTime: String,
    @SerializedName("guests_count")
    val guestsCount: Int,
    val purpose: String
)

data class BookAmenityResponse(
    val status: String,
    val message: String?
)

data class BookingDetails(
    val id: Int,
    @SerializedName("amenity_type")
    val amenityType: String,
    @SerializedName("booking_date")
    val bookingDate: String,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("end_time")
    val endTime: String,
    val status: String
)

data class GetMyBookingsResponse(
    val status: String,
    val bookings: List<BookingDetails>
)

data class Event(
    val id: Int,
    val title: String,
    val description: String?,
    @SerializedName("event_date")
    val eventDate: String,
    @SerializedName("start_time")
    val startTime: String?,
    val location: String?
)

data class GetEventsResponse(
    val status: String,
    val events: List<Event>
)

data class EventDetails(
    val id: Int,
    val title: String,
    val description: String?,
    @SerializedName("event_date")
    val eventDate: String,
    @SerializedName("start_time")
    val startTime: String?,
    @SerializedName("end_time")
    val endTime: String?,
    val location: String?,
    @SerializedName("organized_by")
    val organizedBy: String?
)

data class GetEventDetailsResponse(
    val status: String,
    val event: EventDetails?
)

data class CreateEventRequest(
    @SerializedName("user_id")
    val userId: Int,
    val title: String,
    val description: String?,
    @SerializedName("event_date")
    val eventDate: String,
    @SerializedName("start_time")
    val startTime: String,
    val location: String?
)

data class CreateEventResponse(
    val status: String,
    val message: String?
)

data class Skill(
    val id: Int,
    @SerializedName("skill_name")
    val skillName: String,
    @SerializedName("user_name")
    val userName: String,
    @SerializedName("owner_id")
    val ownerId: Int
)

data class GetSkillsResponse(
    val status: String,
    val skills: List<Skill>
)

data class User(
    val id: Int,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("flat_number")
    val flatNumber: String
)

data class GetUsersResponse(
    val status: String,
    val users: List<User>
)

// New data classes for Help Requests
data class HelpRequest(
    val id: Int,
    val title: String,
    val description: String,
    val urgency: String,
    @SerializedName("user_name")
    val userName: String
)

data class GetHelpRequestsResponse(
    val status: String,
    val requests: List<HelpRequest>
)

data class CreateHelpRequest(
    @SerializedName("user_id")
    val userId: Int,
    val title: String,
    val description: String,
    val urgency: String
)

data class CreateHelpResponse(
    val status: String,
    val message: String?
)

data class AcceptHelpRequest(
    @SerializedName("request_id")
    val requestId: Int,
    @SerializedName("accepted_by_id")
    val acceptedById: Int
)

data class AcceptHelpResponse(
    val status: String,
    val message: String?
)


// --- API Service ---

interface ApiService {
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register.php")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("skillswap.php")
    suspend fun addSkill(@Body request: AddSkillRequest): Response<AddSkillResponse>

    @POST("request_skill.php")
    suspend fun requestSkill(@Body request: SkillRequestRequest): Response<SkillRequestResponse>

    @POST("chats.php")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<SendMessageResponse>

    @POST("get_chat_history.php")
    suspend fun getChatHistory(@Body request: GetChatHistoryRequest): Response<GetChatHistoryResponse>

    @POST("shareitems.php")
    suspend fun shareItem(@Body request: ShareItemRequest): Response<ShareItemResponse>

    @GET("get_items.php")
    suspend fun getItems(): Response<GetItemsResponse>

    @GET("get_item_details.php")
    suspend fun getItemDetails(@Query("id") itemId: Int): Response<GetItemDetailsResponse>

    @POST("borrow_request.php")
    suspend fun requestToBorrow(@Body request: BorrowRequest): Response<BorrowResponse>

    @POST("book_amenity.php")
    suspend fun bookAmenity(@Body request: BookAmenityRequest): Response<BookAmenityResponse>

    @GET("get_my_bookings.php")
    suspend fun getMyBookings(@Query("user_id") userId: Int): Response<GetMyBookingsResponse>
    
    @GET("get_events.php")
    suspend fun getEvents(): Response<GetEventsResponse>

    @GET("get_event_details.php")
    suspend fun getEventDetails(@Query("id") eventId: Int): Response<GetEventDetailsResponse>

    @POST("create_event.php")
    suspend fun createEvent(@Body request: CreateEventRequest): Response<CreateEventResponse>

    @GET("get_skills.php")
    suspend fun getSkills(): Response<GetSkillsResponse>
    
    @GET("get_users.php")
    suspend fun getUsers(): Response<GetUsersResponse>

    // Help Request Endpoints
    @GET("get_help_requests.php")
    suspend fun getHelpRequests(): Response<GetHelpRequestsResponse>

    @POST("create_help_request.php")
    suspend fun createHelpRequest(@Body request: CreateHelpRequest): Response<CreateHelpResponse>

    @POST("accept_help_request.php")
    suspend fun acceptHelpRequest(@Body request: AcceptHelpRequest): Response<AcceptHelpResponse>
}
