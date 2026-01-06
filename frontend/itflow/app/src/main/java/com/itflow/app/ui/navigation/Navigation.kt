package com.itflow.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

// Common screens
import com.itflow.app.ui.screens.SplashScreen
import com.itflow.app.ui.screens.RoleSelectionScreen
import com.itflow.app.ui.screens.common.CreateAccountScreen
import com.itflow.app.ui.screens.common.ForgotPasswordScreen
import com.itflow.app.ui.screens.common.ResetCodeScreen
import com.itflow.app.ui.screens.common.CreateNewPasswordScreen
import com.itflow.app.ui.screens.common.ChangePasswordScreen
import com.itflow.app.ui.screens.common.UserOtpVerificationScreen

// User screens
import com.itflow.app.ui.screens.user.*

// Vendor screens
import com.itflow.app.ui.screens.vendor.*
import com.itflow.app.ui.screens.vendor.VendorOtpVerificationScreen

// Admin screens
import com.itflow.app.ui.screens.admin.*

// Required for reset code
import java.net.URLDecoder

@Composable
fun ITFlowNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        /* ================= SPLASH ================= */
        composable("splash") {
            SplashScreen(navController)
        }

        /* ================= ROLE SELECTION ================= */
        composable("role_selection") {
            RoleSelectionScreen(navController)
        }

        /* ================= USER FLOW ================= */
        composable("user_login") {
            UserLoginScreen(navController)
        }

        composable("user_home") {
            UserMainScreen(navController)
        }

        composable("forgot_password") {
            ForgotPasswordScreen(navController)
        }

        composable("reset_code/{contact}") { backStackEntry ->
            val contact = URLDecoder.decode(
                backStackEntry.arguments?.getString("contact") ?: "",
                "UTF-8"
            )
            ResetCodeScreen(navController, contact)
        }

        composable("create_new_password/{email}") { backStackEntry ->
            val email = URLDecoder.decode(
                backStackEntry.arguments?.getString("email") ?: "",
                "UTF-8"
            )
            CreateNewPasswordScreen(navController, email)
        }
        
        // Legacy route without email (fallback)
        composable("create_new_password") {
            CreateNewPasswordScreen(navController)
        }
        
        composable("change_password/{userType}") { backStackEntry ->
            val userType = backStackEntry.arguments?.getString("userType") ?: "user"
            ChangePasswordScreen(navController, userType)
        }

        composable("rent_devices") {
            UserRentDevicesScreen(navController)
        }
        
        composable("device_details/{deviceId}") { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId")?.toIntOrNull() ?: 0
            DeviceDetailsScreen(navController, deviceId)
        }
        
        composable("device_rental_payment/{amount}") { backStackEntry ->
            val amount = backStackEntry.arguments?.getString("amount") ?: "0.00"
            DeviceRentalPaymentScreen(navController, amount)
        }
        
        composable("device_booking_confirmed") {
            DeviceBookingConfirmedScreen(navController)
        }

        composable("user_book_room") {
            UserBookRoomScreen(navController)
        }

        composable("user_innovation_lab/{propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull() ?: 0
            UserInnovationLabScreen(navController, propertyId)
        }

        composable("user_innovation_booking/{propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull() ?: 0
            UserInnovationBookingScreen(navController, propertyId)
        }

        composable("user_innovation_payment") {
            UserInnovationPaymentScreen(navController)
        }

        composable("user_bundle") {
            UserBundleScreen(navController)
        }

        composable("bundle_payment/{amount}/{deviceIds}/{days}") { backStackEntry ->
            val amount = backStackEntry.arguments?.getString("amount") ?: "0.00"
            val deviceIds = backStackEntry.arguments?.getString("deviceIds") ?: ""
            val days = backStackEntry.arguments?.getString("days")?.toIntOrNull() ?: 1
            BundlePaymentScreen(navController, amount, deviceIds, days)
        }
        
        composable("bundle_confirmed/{count}") { backStackEntry ->
            val count = backStackEntry.arguments?.getString("count")?.toIntOrNull() ?: 1
            BundleConfirmedScreen(navController, count)
        }

        composable("recommended_details") {
            RecommendedDetailsScreen(navController)
        }

        composable("user_recommended_devices_booking") {
            UserRecommendedDeviceBookingScreen(navController)
        }

        composable("recommended_devices_payment") {
            UserRecommendedDevicesPaymentScreen(navController)
        }

        composable("user_active_rentals") {
            UserActiveRentalsScreen(navController)
        }

        composable("user_my_rentals") {
            UserMyRentalsScreen(navController)
        }
        
        composable("user_rental_history") {
            UserRentalHistoryScreen(navController)
        }
        
        composable("user_rent_spaces") {
            UserRentSpacesScreen(navController)
        }
        
        composable("user_space_bookings") {
            UserSpaceBookingsScreen(navController)
        }
        
        composable("user_active_rentals") {
            UserActiveRentalsScreen(navController)
        }
        
        composable("user_upcoming_returns") {
            UserUpcomingReturnsScreen(navController)
        }

        composable("extend_rental_payment/{amount}/{rentalId}/{days}") { backStackEntry ->
            val amount = backStackEntry.arguments?.getString("amount") ?: "0.00"
            val rentalId = backStackEntry.arguments?.getString("rentalId")?.toIntOrNull() ?: 0
            val days = backStackEntry.arguments?.getString("days")?.toIntOrNull() ?: 1
            ExtendRentalPaymentScreen(navController, amount, rentalId, days)
        }
        
        composable("user_extend_confirmed") {
            UserExtendPaymentConfirmedScreen(navController)
        }

        composable("user_report_issues") {
            UserReportIssuesScreen(navController)
        }

        composable("user_support") {
            UserSupportScreen(navController)
        }
        
        composable("user_faqs") {
            UserFAQsScreen(navController)
        }

        composable("user_chat_ai") {
            UserChatWithAIScreen(navController)
        }

        composable("user_human_support") {
            UserHumanSupportScreen(navController)
        }

        composable("user_book_engineer") {
            UserBookEngineerScreen(navController)
        }

        composable("user_my_tickets") {
            UserMyTicketsScreen(navController)
        }

        composable("user_profile") {
            UserProfileScreen(navController)
        }

        composable("USER_RENTAL_HISTORY") {
            UserRentalHistoryScreen(navController)
        }

        composable("USER_VERIFICATION_STATUS") {
            UserVerificationStatusScreen(navController)
        }

        composable("USER_PAYMENT_METHODS") {
            UserPaymentMethodsScreen(navController)
        }

        composable("USER_SETTINGS") {
            UserSettingsScreen(navController)
        }

        composable("USER_PERSONAL_INFORMATION") {
            UserPersonalInformationScreen(navController)
        }

        composable("USER_CHANGE_PASSWORD") {
            UserChangePasswordScreen(navController)
        }

        composable("USER_NOTIFICATIONS") {
            UserNotificationScreen(navController)
        }

        composable("user_privacy_settings") {
            UserPrivacySettingsScreen(navController)
        }

        composable("user_tickets") {
            UserTicketsScreen(navController)
        }

        composable("user_chat/{vendorId}/{vendorName}/{itemName}") { backStackEntry ->
            val vendorId = backStackEntry.arguments?.getString("vendorId")?.toIntOrNull() ?: 0
            val vendorName = backStackEntry.arguments?.getString("vendorName") ?: ""
            val itemName = backStackEntry.arguments?.getString("itemName") ?: ""
            UserDirectChatScreen(navController, vendorId, vendorName, itemName)
        }

        /* ================= VENDOR FLOW ================= */
        composable("vendor_login") {
            VendorLoginScreen(navController)
        }

        composable("vendor_forgot_password") {
            VendorForgotPasswordScreen(navController)
        }

        composable("vendor_reset_code/{contact}") { backStackEntry ->
            val contact = URLDecoder.decode(
                backStackEntry.arguments?.getString("contact") ?: "",
                "UTF-8"
            )
            VendorResetCodeScreen(navController, contact)
        }

        composable("vendor_create_new_password/{email}") { backStackEntry ->
            val email = URLDecoder.decode(
                backStackEntry.arguments?.getString("email") ?: "",
                "UTF-8"
            )
            VendorCreateNewPasswordScreen(navController, email)
        }
        
        // Legacy route without email (fallback)
        composable("vendor_create_new_password") {
            VendorCreateNewPasswordScreen(navController)
        }

        composable("vendor_create_account") {
            VendorCreateAccountScreen(navController)
        }

        composable("vendor_home") {
            VendorMainScreen(navController)
        }

        composable("vendor_inventory") {
            MyInventoryScreen(navController)
        }

        composable("vendor_my_bids") {
            VendorMyBidsScreen(navController)
        }

        composable("vendor_analytics") {
            VendorAnalyticsScreen(navController)
        }

        composable("vendor_support") {
            VendorSupportScreen(navController)
        }

        composable("vendor_tickets") {
            VendorTicketsScreen(navController)
        }

        composable("vendor_profile") {
            VendorProfileScreen(navController)
        }

        composable("vendor_chat_ai") {
            VendorChatWithAIScreen(navController)
        }

        composable("vendor_human_support") {
            VendorHumanSupportScreen(navController)
        }
        
        composable("vendor_faqs") {
            VendorFAQsScreen(navController)
        }

        composable("VENDOR_BOOK_ENGINEER") {
            VendorBookEngineerScreen(navController)
        }

        composable("VENDOR_MY_TICKETS") {
            VendorMyTicketsScreen(navController)
        }

        // Vendor Add/Edit Device (id = 0 for add, otherwise edit)
        composable("vendor_add_device/{deviceId}") { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId")?.toIntOrNull()
            VendorAddDeviceScreen(navController, deviceId)
        }

        composable("vendor_add_device") {
            VendorAddDeviceScreen(navController, null)
        }

        // Vendor Add/Edit Property (id = 0 for add, otherwise edit)
        composable("vendor_add_property/{propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull()
            VendorAddPropertyScreen(navController, propertyId)
        }

        composable("vendor_add_property") {
            VendorAddPropertyScreen(navController, null)
        }

        /* ================= ADMIN FLOW ================= */
        composable("admin_login") {
            AdminLoginScreen(navController)
        }

        composable("admin_home") {
            AdminMainScreen(navController)
        }

        composable("admin_forgot_password") {
            AdminForgotPasswordScreen(navController)
        }

        composable("admin_create_account") {
            AdminCreateAccountScreen(navController)
        }

        composable("admin_reset_code/{contact}") { backStackEntry ->
            val contact = URLDecoder.decode(
                backStackEntry.arguments?.getString("contact") ?: "",
                "UTF-8"
            )
            AdminResetCodeScreen(navController, contact)
        }

        composable("admin_create_new_password") {
            AdminCreateNewPasswordScreen(navController)
        }

        composable("admin_analytics") {
            AdminAnalyticsScreen(navController)
        }

        composable("admin_inventory") {
            AdminInventoryScreen(navController)
        }

        composable("admin_device_details/{deviceId}") { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId")?.toIntOrNull() ?: 0
            DeviceDetailsScreen(navController, deviceId, isReadOnly = true)
        }

        composable("admin_tenders") {
            AdminTendersScreen(navController)
        }

        composable("admin_approvals") {
            AdminApprovalsScreen(navController)
        }

        composable("admin_profile") {
            AdminProfileScreen(navController)
        }

        /* ================= COMMON ================= */
        composable("create_account") {
            CreateAccountScreen(navController)
        }
        
        composable("user_otp_verification/{email}") { backStackEntry ->
            val email = URLDecoder.decode(
                backStackEntry.arguments?.getString("email") ?: "",
                "UTF-8"
            )
            UserOtpVerificationScreen(navController, email)
        }
        
        composable("vendor_otp_verification/{email}") { backStackEntry ->
            val email = URLDecoder.decode(
                backStackEntry.arguments?.getString("email") ?: "",
                "UTF-8"
            )
            VendorOtpVerificationScreen(navController, email)
        }
    }
}
