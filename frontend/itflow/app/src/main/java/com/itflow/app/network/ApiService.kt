package com.itflow.app.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    
    // ============ AUTH ENDPOINTS ============
    @POST("user_register.php")
    suspend fun registerUser(@Body request: UserRegisterRequest): Response<ApiResponse>
    
    @POST("user_login.php")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("vendor_register.php")
    suspend fun registerVendor(@Body request: VendorRegisterRequest): Response<ApiResponse>
    
    @POST("vendor_login.php")
    suspend fun loginVendor(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("admin_login.php")
    suspend fun loginAdmin(@Body request: LoginRequest): Response<LoginResponse>

    @POST("forgot_password.php")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ApiResponse>

    @POST("verify_reset_code.php")
    suspend fun verifyResetCode(@Body request: VerifyResetCodeRequest): Response<ApiResponse>

    @POST("reset_password.php")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<ApiResponse>
    
    // ============ PROFILE ENDPOINTS ============
    @POST("get_user_profile.php")
    suspend fun getUserProfile(@Body request: UserIdRequest): Response<UserProfileResponse>
    
    @POST("update_user_profile.php")
    suspend fun updateUserProfile(@Body request: UpdateProfileRequest): Response<ApiResponse>
    
    @POST("get_vendor_profile.php")
    suspend fun getVendorProfile(@Body request: VendorIdRequest): Response<VendorProfileResponse>
    
    @POST("update_vendor_profile.php")
    suspend fun updateVendorProfile(@Body request: UpdateProfileRequest): Response<ApiResponse>

    @GET("get_admin_profile.php")
    suspend fun getAdminProfile(): Response<AdminProfileResponse>

    @POST("update_admin_profile.php")
    suspend fun updateAdminProfile(@Body request: UpdateProfileRequest): Response<ApiResponse>
    
    // ============ VENDOR MANAGEMENT (ADMIN) ============
    @GET("get_pending_vendors.php")
    suspend fun getPendingVendors(): Response<VendorsResponse>
    
    @GET("get_vendor_stats.php")
    suspend fun getVendorStats(): Response<InventoryStatsResponse> // Reusing InventoryStatsResponse structure if compatible or create new
    
    @POST("vendor_action.php")
    suspend fun vendorAction(@Body request: VerifyVendorRequest): Response<ApiResponse>

    @POST("get_inventory_stats.php")
    suspend fun getInventoryStats(@Body request: InventoryStatsRequest): Response<InventoryStatsResponse>
    
    // ============ INVENTORY / DEVICES ============
    @POST("get_vendor_devices.php")
    suspend fun getVendorDevices(@Body request: VendorIdRequest): Response<InventoryResponse>
    
    @POST("add_device.php")
    suspend fun addDevice(@Body request: AddDeviceRequest): Response<ApiResponse>
    
    @POST("update_device.php")
    suspend fun updateDevice(@Body request: EditDeviceRequest): Response<ApiResponse>
    
    @POST("delete_device.php")
    suspend fun deleteDevice(@Body request: DeleteDeviceRequest): Response<ApiResponse>
    
    @GET("get_all_devices.php")
    suspend fun getAllDevices(): Response<BrowseDevicesResponse> // Create BrowseDevicesResponse mapping
    
    @POST("get_device_details.php")
    suspend fun getDeviceDetails(@Body request: DeviceIdRequest): Response<DeviceDetailsResponse>
    
    // ============ RENTALS ============
    @POST("create_rental.php")
    suspend fun createRental(@Body request: CreateRentalRequest): Response<CreateRentalResponse>
    
    @POST("get_user_rentals.php")
    suspend fun getUserRentals(@Body request: UserRentalsRequest): Response<UserRentalsResponse>
    
    @POST("get_rental_details.php")
    suspend fun getRentalDetails(@Body request: RentalDetailsRequest): Response<RentalDetailsResponse>
    
    @POST("update_rental_status.php")
    suspend fun updateRentalStatus(@Body request: UpdateRentalStatusRequest): Response<ApiResponse>
    
    @POST("cancel_rental.php")
    suspend fun cancelRental(@Body request: CancelRentalRequest): Response<ApiResponse>
    
    @POST("get_all_rentals.php")
    suspend fun getAllRentals(@Body request: AdminRentalsRequest): Response<AdminRentalsResponse>
    
    @POST("get_ai_recommendations.php")
    suspend fun getAiRecommendations(@Body request: UserIdRequest): Response<AiRecommendationsResponse>
    
    @POST("get_vendor_rentals.php")
    suspend fun getVendorRentals(@Body request: VendorRentalsRequest): Response<VendorRentalsResponse>
    
    // ============ PROPERTIES / SPACES ============
    @POST("add_property.php")
    suspend fun addProperty(@Body request: AddPropertyRequest): Response<PropertyResponse>
    
    @POST("get_vendor_properties.php")
    suspend fun getVendorProperties(@Body request: VendorIdRequest): Response<PropertiesResponse>
    
    @GET("get_all_properties.php")
    suspend fun getAllProperties(): Response<PropertiesResponse>
    
    @POST("update_property.php")
    suspend fun updateProperty(@Body request: UpdatePropertyRequest): Response<ApiResponse>
    
    @POST("create_space_booking.php")
    suspend fun createSpaceBooking(@Body request: CreateSpaceBookingRequest): Response<SpaceBookingResponse>
    
    @POST("get_user_space_bookings.php")
    suspend fun getUserSpaceBookings(@Body request: UserSpaceBookingsRequest): Response<SpaceBookingsResponse>
    
    @POST("cancel_space_booking.php")
    suspend fun cancelSpaceBooking(@Body request: CancelSpaceBookingRequest): Response<ApiResponse>
    
    @POST("extend_rental.php")
    suspend fun extendRental(@Body request: ExtendRentalRequest): Response<ExtendRentalResponse>
    
    @POST("get_vendor_space_bookings.php")
    suspend fun getVendorSpaceBookings(@Body request: VendorSpaceBookingsRequest): Response<VendorSpaceBookingsResponse>
    
    @POST("update_space_booking_status.php")
    suspend fun updateSpaceBookingStatus(@Body request: UpdateSpaceBookingStatusRequest): Response<ApiResponse>
    
    // ============ TENDERS ============
    @POST("create_tender.php")
    suspend fun createTender(@Body request: CreateTenderRequest): Response<CreateTenderResponse>
    
    @GET("get_open_tenders.php")
    suspend fun getOpenTenders(): Response<TendersResponse>
    
    @POST("submit_bid.php")
    suspend fun submitBid(@Body request: SubmitBidRequest): Response<ApiResponse>
    
    @POST("get_vendor_bids.php")
    suspend fun getVendorBids(@Body request: VendorIdRequest): Response<VendorBidsResponse>
    
    @POST("update_tender.php")
    suspend fun updateTender(@Body request: UpdateTenderRequest): Response<ApiResponse>
    
    @GET("get_admin_tenders.php")
    suspend fun getAdminTenders(): Response<TendersResponse>
    
    @POST("get_tender_bids.php")
    suspend fun getTenderBids(@Body request: TenderIdRequest): Response<VendorBidsResponse>
    
    // ============ SUPPORT TICKETS ============
    @POST("create_ticket.php")
    suspend fun createTicket(@Body request: CreateTicketRequest): Response<CreateTicketResponse>
    
    @POST("get_user_tickets.php")
    suspend fun getUserTickets(@Body request: UserTicketsRequest): Response<TicketsResponse>
    
    @POST("get_vendor_tickets.php")
    suspend fun getVendorTickets(@Body request: VendorTicketsRequest): Response<TicketsResponse>
    
    @POST("update_ticket.php")
    suspend fun updateTicket(@Body request: UpdateTicketRequest): Response<ApiResponse>
    
    // ============ CHAT ============
    @POST("send_chat_message.php")
    suspend fun sendChatMessage(@Body request: SendChatMessageRequest): Response<ApiResponse>
    
    @POST("get_chat_messages.php")
    suspend fun getChatMessages(@Body request: GetChatMessagesRequest): Response<ChatMessagesResponse>
    
    @POST("get_user_chat_contacts.php")
    suspend fun getUserChatContacts(@Body request: UserIdRequest): Response<UserChatContactsResponse>
    
    @POST("get_vendor_chat_contacts.php")
    suspend fun getVendorChatContacts(@Body request: VendorIdRequest): Response<VendorChatContactsResponse>
    
    // ============ AI CHAT ============
    @POST("ai_chat.php")
    suspend fun sendAiChatMessage(@Body request: AiChatRequest): Response<AiChatResponse>
    
    // ============ ANALYTICS ============
    @POST("get_vendor_analytics.php")
    suspend fun getVendorAnalytics(@Body request: VendorIdRequest): Response<VendorAnalyticsResponse>
    
    @GET("get_admin_analytics.php")
    suspend fun getAdminAnalytics(): Response<AdminAnalyticsResponse>
    
    // ============ RATINGS ============
    @POST("submit_rating.php")
    suspend fun submitRating(@Body request: SubmitRatingRequest): Response<ApiResponse>
    
    @POST("get_rating.php")
    suspend fun getRating(@Body request: GetRatingRequest): Response<RatingResponse>
    
    // ============ CHANGE PASSWORD ============
    @POST("change_password.php")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse>
    
    // ============ OTP VERIFICATION ============
    @POST("send_otp.php")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>
    
    @POST("verify_otp.php")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<ApiResponse>
    
    @POST("resend_otp.php")
    suspend fun resendOtp(@Body request: ResendOtpRequest): Response<ApiResponse>
    
    // ============ IMAGE UPLOAD ============
    @retrofit2.http.Multipart
    @POST("upload_image.php")
    suspend fun uploadImage(
        @retrofit2.http.Part image: okhttp3.MultipartBody.Part,
        @retrofit2.http.Part("type") type: okhttp3.RequestBody,
        @retrofit2.http.Part("id") id: okhttp3.RequestBody? = null
    ): Response<ImageUploadResponse>
}

// ============ REQUEST MODELS ============

data class TenderIdRequest(val tender_id: Int)
data class UserIdRequest(val user_id: Int)
data class VendorIdRequest(val vendor_id: Int)
data class DeviceIdRequest(val device_id: Int)
data class RentalDetailsRequest(val rental_id: Int)
data class ImageUploadResponse(val success: Boolean, val message: String, val image_url: String? = null, val filename: String? = null)

data class UserRegisterRequest(
    val full_name: String,
    val email: String,
    val phone: String,
    val aadhaar: String? = null,
    val password: String,
    val role: String = "User"
)

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String
)

data class VendorRegisterRequest(
    val company_name: String,
    val contact_person: String,
    val email: String,
    val phone: String,
    val password: String,
    val gst_number: String? = null,
    val address: String? = null,
    val service_type: String? = null
)

data class ForgotPasswordRequest(val contact: String, val role: String)
data class VerifyResetCodeRequest(val contact: String, val code: String, val role: String)
data class ResetPasswordRequest(val contact: String, val new_password: String, val role: String)

// OTP Request Models
data class SendOtpRequest(
    val email: String,
    val user_type: String, // "user" or "vendor"
    val full_name: String? = null,
    val phone: String? = null,
    val aadhaar: String? = null,
    val password: String? = null,
    val role: String? = null,
    val company_name: String? = null,
    val contact_person: String? = null,
    val gst_number: String? = null,
    val address: String? = null,
    val service_type: String? = null,
    val id_proof_url: String? = null
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class ResendOtpRequest(
    val email: String
)

data class SendOtpResponse(
    val success: Boolean,
    val message: String,
    val email: String? = null
)

data class VerifyVendorRequest(val vendor_id: Int, val action: String, val rejection_reason: String? = null)

data class AddDeviceRequest(
    val vendor_id: Int,
    val name: String,
    val category: String,
    val quantity: Int,
    val daily_rate: Double,
    val image_url: String? = null,
    val description: String? = null,
    val specifications: String? = null
)

data class EditDeviceRequest(
    val device_id: Int,
    val name: String,
    val category: String,
    val quantity: Int,
    val daily_rate: Double,
    val description: String? = null,
    val specifications: String? = null,
    val image_url: String? = null
)

// Alias for screens using UpdateDeviceRequest
typealias UpdateDeviceRequest = EditDeviceRequest

data class DeleteDeviceRequest(val device_id: Int, val vendor_id: Int)

data class UpdateProfileRequest(
    val user_id: Int? = null,
    val vendor_id: Int? = null,
    val full_name: String? = null,
    val company_name: String? = null,
    val contact_person: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val aadhaar: String? = null,
    val gst_number: String? = null,
    val admin_id: Int? = null,
    val username: String? = null,
    val id_proof_url: String? = null
)

data class InventoryStatsRequest(val vendor_id: Int)

data class CreateRentalRequest(
    val user_id: Int,
    val device_id: Int,
    val start_date: String,
    val end_date: String
)

data class UserRentalsRequest(val user_id: Int, val status: String? = null)
data class UpdateRentalStatusRequest(val rental_id: Int, val status: String)
data class CancelRentalRequest(val rental_id: Int, val user_id: Int)
data class VendorRentalsRequest(val vendor_id: Int)

data class AddPropertyRequest(
    val vendor_id: Int,
    val name: String,
    val property_type: String,
    val capacity: Int,
    val hourly_rate: Double,
    val daily_rate: Double? = null,
    val amenities: String? = null,
    val location: String? = null,
    val description: String? = null,
    val image_url: String? = null
)

data class UpdatePropertyRequest(
    val property_id: Int,
    val action: String? = null,
    val name: String? = null,
    val property_type: String? = null,
    val capacity: Int? = null,
    val hourly_rate: Double? = null,
    val daily_rate: Double? = null,
    val amenities: String? = null,
    val location: String? = null,
    val description: String? = null,
    val status: String? = null,
    val image_url: String? = null
)

data class CreateSpaceBookingRequest(
    val user_id: Int,
    val property_id: Int,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val notes: String? = null
)

data class UserSpaceBookingsRequest(val user_id: Int, val status: String? = null)
data class CancelSpaceBookingRequest(val booking_id: Int, val user_id: Int)
data class VendorSpaceBookingsRequest(val vendor_id: Int, val status: String? = null)
data class UpdateSpaceBookingStatusRequest(val booking_id: Int, val status: String, val vendor_id: Int? = null)

data class CreateTenderRequest(
    val title: String,
    val description: String?,
    val category: String?,
    val quantity: Int,
    val base_price: Double,
    val bid_start_time: String,
    val bid_end_time: String,
    val status: String? = null
)

data class UpdateTenderRequest(
    val tender_id: Int,
    val status: String? = null,
    val winner_vendor_id: Int? = null,
    val winning_bid: Double? = null
)

data class SubmitBidRequest(
    val tender_id: Int,
    val vendor_id: Int,
    val bid_amount: Double,
    val notes: String? = null
)

// ============ RESPONSE MODELS ============

data class ApiResponse(val success: Boolean, val message: String)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user_id: Int? = null,
    val role: String? = null,
    val full_name: String? = null,
    val company_name: String? = null
)

data class VendorsResponse(val success: Boolean, val count: Int, val vendors: List<Vendor>)

data class Vendor(
    val id: Int,
    val company_name: String,
    val contact_person: String,
    val email: String,
    val phone: String,
    val is_verified: Int,
    val rating: String,
    val service_type: String?,
    val created_at: String,
    val gst_number: String? = null,
    val id_proof_url: String? = null
)

data class UserProfileResponse(val success: Boolean, val message: String? = null, val user: UserProfile? = null)
data class UserProfile(
    val id: Int,
    val full_name: String,
    val email: String,
    val phone: String,
    val aadhaar: String? = null,
    val role: String? = null,
    val address: String? = null,
    val created_at: String? = null
)

data class VendorProfileResponse(val success: Boolean, val message: String? = null, val vendor: VendorProfile? = null)
data class VendorProfile(
    val id: Int,
    val company_name: String,
    val contact_person: String,
    val email: String,
    val phone: String,
    val address: String?,
    val gst_number: String?,
    val service_type: String?,
    val is_verified: Int,
    val verification_status: String? = null,
    val rejection_reason: String? = null,
    val id_proof_url: String? = null,
    val rating: String?,
    val created_at: String?
) {
    // Alias for backwards compatibility with screens using owner_name
    val owner_name: String get() = contact_person
}

data class AdminProfileResponse(val success: Boolean, val admin: AdminProfile)
data class AdminProfile(
    val id: Int,
    val username: String,
    val email: String,
    val phone: String?
)

data class InventoryResponse(val success: Boolean, val count: Int, val inventory: List<Device>)
data class Device(
    val id: Int,
    val vendor_id: Int,
    val name: String,
    val category: String,
    val description: String?,
    val quantity: Int,
    val available_quantity: Int,
    val daily_rate: String,
    val image_url: String?,
    val specifications: String?,
    val status: String,
    val vendor_name: String? = null,
    val vendor_rating: String? = null,
    val created_at: String? = null
)

data class InventoryStatsResponse(
    val success: Boolean,
    val total_devices: Int,
    val active_rentals: Int,
    val total_earnings: String?
)

data class BrowseDevicesResponse(
    val success: Boolean,
    val devices: List<Device>
)

data class BrowseDevice(
    val id: Int,
    val name: String,
    val category: String,
    val daily_rate: String,
    val quantity: Int,
    val description: String?,
    val status: String,
    val image_url: String? = null,
    val created_at: String?,
    val vendor_id: Int,
    val vendor_name: String,
    val vendor_rating: String?
)

data class DeviceDetailsResponse(val success: Boolean, val message: String? = null, val device: DeviceDetails? = null)
data class DeviceDetails(
    val id: Int,
    val name: String,
    val category: String,
    val daily_rate: String,
    val quantity: Int,
    val description: String?,
    val status: String,
    val created_at: String?,
    val vendor_id: Int,
    val vendor_name: String,
    val contact_person: String?,
    val vendor_email: String?,
    val vendor_phone: String?,
    val vendor_rating: String?,
    val image_url: String? = null
)

data class CreateRentalResponse(
    val success: Boolean,
    val message: String,
    val rental_id: Int? = null,
    val total_amount: Double? = null
)

data class UserRentalsResponse(val success: Boolean, val count: Int, val rentals: List<UserRental>)
data class UserRental(
    val id: Int,
    val start_date: String,
    val end_date: String,
    val total_amount: String,
    val status: String,
    val created_at: String?,
    val device_name: String,
    val category: String,
    val daily_rate: String,
    val image_url: String?,
    val vendor_company_name: String,
    val device_id: Int,
    val vendor_id: Int? = null
)

data class RentalDetailsResponse(val success: Boolean, val rental: RentalDetails)
data class RentalDetails(
    val id: Int,
    val user_id: Int,
    val device_id: Int,
    val start_date: String,
    val end_date: String,
    val total_amount: String,
    val status: String,
    val created_at: String?,
    val device_name: String,
    val category: String,
    val vendor_name: String,
    val vendor_phone: String,
    val vendor_email: String,
    val user_name: String,
    val user_phone: String,
    val user_email: String
)

data class VendorRentalsResponse(val success: Boolean, val count: Int, val rentals: List<VendorRental>)
data class VendorRental(
    val id: Int,
    val start_date: String,
    val end_date: String,
    val total_amount: String,
    val status: String,
    val created_at: String?,
    val device_id: Int,
    val device_name: String,
    val category: String,
    val daily_rate: String,
    val user_id: Int,
    val user_name: String,
    val user_email: String?,
    val user_phone: String?
)

data class PropertyResponse(val success: Boolean, val message: String, val property_id: Int? = null)
data class PropertiesResponse(val success: Boolean, val count: Int, val properties: List<RentalProperty>)
data class RentalProperty(
    val id: Int,
    val vendor_id: Int,
    val name: String,
    val property_type: String,
    val capacity: Int,
    val hourly_rate: String,
    val daily_rate: String?,
    val amenities: String?,
    val location: String?,
    val description: String?,
    val status: String,
    val image_url: String? = null,
    val created_at: String?,
    val vendor_name: String? = null,
    val vendor_rating: String? = null
)

data class SpaceBookingResponse(val success: Boolean, val message: String, val booking_id: Int? = null, val total_amount: Double? = null, val hours: Double? = null)
data class SpaceBookingsResponse(val success: Boolean, val count: Int, val bookings: List<SpaceBooking>)
data class SpaceBooking(
    val id: Int,
    val user_id: Int,
    val property_id: Int,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val total_amount: String,
    val status: String,
    val notes: String?,
    val created_at: String?,
    val property_name: String,
    val property_type: String,
    val location: String?,
    val hourly_rate: String,
    val vendor_name: String,
    val vendor_id: Int? = null
)

data class VendorSpaceBookingsResponse(val success: Boolean, val count: Int, val bookings: List<VendorSpaceBooking>)
data class VendorSpaceBooking(
    val id: Int,
    val property_id: Int,
    val user_id: Int,
    val booking_date: String,
    val start_time: String,
    val end_time: String,
    val total_amount: String,
    val status: String,
    val notes: String?,
    val created_at: String?,
    val property_name: String,
    val property_type: String,
    val location: String?,
    val hourly_rate: String,
    val user_name: String,
    val user_email: String?,
    val user_phone: String?
)

data class CreateTenderResponse(val success: Boolean, val message: String, val tender_id: Int? = null)
data class TendersResponse(val success: Boolean, val count: Int, val tenders: List<Tender>)
data class VendorBidsResponse(val success: Boolean, val count: Int, val bids: List<TenderBid>)

data class Tender(
    val id: Int,
    val title: String,
    val description: String?,
    val category: String?,
    val quantity: Int,
    val base_price: String,
    val bid_start_time: String,
    val bid_end_time: String,
    val status: String,
    val winner_vendor_id: Int?,
    val winning_bid: String?,
    val created_at: String?,
    val bid_count: Int? = 0,
    val highest_bid: String? = null,
    val winner_name: String? = null
)

data class TenderBid(
    val id: Int,
    val tender_id: Int,
    val vendor_id: Int,
    val bid_amount: String,
    val notes: String?,
    val bid_time: String?,
    val tender_title: String,
    val bid_end_time: String,
    val tender_status: String,
    val winner_vendor_id: Int?,
    val vendor_name: String? = null,
    val vendor_rating: String? = null,
    val vendor_phone: String? = null,
    val vendor_email: String? = null
)

// ============ SUPPORT TICKET MODELS ============

data class CreateTicketRequest(
    val user_id: Int,
    val subject: String,
    val description: String,
    val ticket_type: String = "device", // "device" or "space"
    val rental_id: Int? = null,
    val booking_id: Int? = null,
    val priority: String = "medium" // low, medium, high, urgent
)

data class CreateTicketResponse(
    val success: Boolean,
    val message: String,
    val ticket_id: Int? = null
)

data class UserTicketsRequest(val user_id: Int, val status: String? = null)
data class VendorTicketsRequest(val vendor_id: Int, val status: String? = null)

data class UpdateTicketRequest(
    val ticket_id: Int,
    val vendor_id: Int? = null,
    val status: String? = null, // open, in_progress, resolved, closed
    val vendor_response: String? = null
)

data class TicketsResponse(val success: Boolean, val count: Int, val tickets: List<SupportTicket>)

data class SupportTicket(
    val id: Int,
    val user_id: Int,
    val vendor_id: Int,
    val rental_id: Int?,
    val booking_id: Int?,
    val ticket_type: String,
    val subject: String,
    val description: String,
    val status: String,
    val priority: String,
    val vendor_response: String?,
    val created_at: String?,
    val resolved_at: String?,
    val vendor_name: String? = null,
    val user_name: String? = null,
    val user_email: String? = null,
    val user_phone: String? = null,
    val item_name: String? = null,
    val item_type: String? = null,
    val item_category: String? = null
)

// ============ CHAT MODELS ============

data class SendChatMessageRequest(
    val sender_type: String, // "user" or "vendor"
    val sender_id: Int,
    val receiver_type: String, // "user" or "vendor"
    val receiver_id: Int,
    val message: String
)

data class GetChatMessagesRequest(
    val user_id: Int,
    val vendor_id: Int,
    val requester_type: String = "user" // marks messages as read for this type
)

data class ChatMessagesResponse(val success: Boolean, val count: Int, val messages: List<ChatMessage>)

data class ChatMessage(
    val id: Int,
    val sender_type: String,
    val sender_id: Int,
    val receiver_type: String,
    val receiver_id: Int,
    val message: String,
    val is_read: Boolean?,
    val created_at: String?
)

data class UserChatContactsResponse(val success: Boolean, val count: Int, val contacts: List<UserChatContact>)

data class UserChatContact(
    val vendor_id: Int,
    val company_name: String,
    val email: String?,
    val phone: String?,
    val item_name: String?,
    val booking_type: String?,
    val unread_count: Int,
    val last_message: String?,
    val last_message_time: String?
)

data class VendorChatContactsResponse(val success: Boolean, val count: Int, val contacts: List<VendorChatContact>)

data class VendorChatContact(
    val user_id: Int,
    val full_name: String,
    val email: String?,
    val phone: String?,
    val item_name: String?,
    val booking_type: String?,
    val unread_count: Int,
    val last_message: String?,
    val last_message_time: String?
)

// ============ AI CHAT MODELS ============

data class AiChatRequest(
    val message: String,
    val user_type: String = "user" // "user" or "vendor"
)

data class AiChatResponse(
    val success: Boolean,
    val response: String? = null,
    val message: String? = null // Error message if success is false
)

// ============ ADMIN RENTALS MODELS ============

data class AdminRentalsRequest(
    val status: String? = null // optional filter
)

data class AdminRentalsResponse(
    val success: Boolean,
    val count: Int,
    val rentals: List<AdminRental>,
    val stats: AdminRentalStats?
)

data class AdminRental(
    val id: Int,
    val user_id: Int?,
    val device_id: Int?,
    val start_date: String,
    val end_date: String,
    val total_amount: String?,
    val status: String,
    val created_at: String?,
    val user_name: String?,
    val user_email: String?,
    val device_name: String?,
    val category: String?,
    val daily_rate: String?,
    val image_url: String?,
    val vendor_company_name: String?
)

data class AdminRentalStats(
    val total_rentals: Int?,
    val active_rentals: Int?,
    val pending_rentals: Int?,
    val completed_rentals: Int?,
    val total_revenue: String?
)

// ============ AI RECOMMENDATIONS MODELS ============

data class AiRecommendationsResponse(
    val success: Boolean,
    val count: Int,
    val recommendations: List<RecommendedDevice>
)

data class RecommendedDevice(
    val id: Int,
    val name: String,
    val description: String?,
    val category: String?,
    val daily_rate: String?,
    val image_url: String?,
    val vendor_name: String?,
    val recommendation_reason: String?
)

// ============ ANALYTICS MODELS ============

data class VendorAnalyticsResponse(
    val success: Boolean,
    val analytics: VendorAnalytics?
)

data class VendorAnalytics(
    val total_revenue: Double,
    val total_bookings: Int,
    val active_bookings: Int,
    val device_count: Int,
    val device_available: Int,
    val space_count: Int,
    val space_available: Int,
    val rating: String?,
    val top_devices: List<TopDevice>
)

data class TopDevice(
    val name: String,
    val category: String?,
    val rental_count: Int,
    val revenue: Double
)

data class AdminAnalyticsResponse(
    val success: Boolean,
    val analytics: AdminAnalytics?
)

data class AdminAnalytics(
    val total_revenue: Double,
    val total_users: Int,
    val total_vendors: Int,
    val pending_vendors: Int,
    val total_devices: Int,
    val total_spaces: Int,
    val total_rentals: Int,
    val active_rentals: Int,
    val total_space_bookings: Int,
    val total_tenders: Int,
    val open_tenders: Int,
    val revenue_by_category: List<CategoryRevenue>,
    val top_vendors: List<TopVendor>
)

data class CategoryRevenue(
    val category: String,
    val revenue: Double,
    val count: Int
)

data class TopVendor(
    val id: Int,
    val company_name: String,
    val rating: String?,
    val revenue: Double,
    val rental_count: Int
)

// ============ RATING MODELS ============

data class SubmitRatingRequest(
    val user_id: Int,
    val booking_type: String,  // "rental" or "space"
    val booking_id: Int,
    val rating: Float,
    val review: String? = null
)

data class GetRatingRequest(
    val booking_type: String,
    val booking_id: Int
)

data class RatingResponse(
    val success: Boolean,
    val rating: BookingRating?
)

data class BookingRating(
    val id: Int,
    val user_id: Int,
    val user_name: String?,
    val vendor_id: Int,
    val rating: Float,
    val review: String?,
    val created_at: String?
)

// ============ CHANGE PASSWORD ============
data class ChangePasswordRequest(
    val user_type: String, // "user" or "vendor"
    val user_id: Int,
    val current_password: String,
    val new_password: String
)

// ============ EXTEND RENTAL ============
data class ExtendRentalRequest(
    val rental_id: Int,
    val user_id: Int,
    val new_end_date: String
)

data class ExtendRentalResponse(
    val success: Boolean,
    val message: String,
    val additional_days: Int? = null,
    val additional_cost: Double? = null,
    val new_total: Double? = null,
    val new_end_date: String? = null
)
