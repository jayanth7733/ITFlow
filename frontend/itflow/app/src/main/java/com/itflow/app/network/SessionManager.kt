package com.itflow.app.network

/**
 * Simple session manager to store logged-in user/vendor data
 */
object SessionManager {
    
    // Vendor session
    private var _vendorId: Int? = null
    private var _vendorName: String? = null
    private var _vendorEmail: String? = null
    
    // User session
    private var _userId: Int? = null
    private var _userName: String? = null
    private var _userEmail: String? = null
    private var _userRole: String? = null
    
    // Vendor getters
    val vendorId: Int? get() = _vendorId
    val vendorName: String? get() = _vendorName
    val vendorEmail: String? get() = _vendorEmail
    val isVendorLoggedIn: Boolean get() = _vendorId != null
    
    // User getters
    val userId: Int? get() = _userId
    val userName: String? get() = _userName
    val userEmail: String? get() = _userEmail
    val userRole: String? get() = _userRole
    val isUserLoggedIn: Boolean get() = _userId != null
    
    // Save vendor session after login
    fun saveVendorSession(id: Int, companyName: String, email: String) {
        _vendorId = id
        _vendorName = companyName
        _vendorEmail = email
    }
    
    // Save user session after login
    fun saveUserSession(id: Int, fullName: String, email: String, role: String) {
        _userId = id
        _userName = fullName
        _userEmail = email
        _userRole = role
    }
    
    // Clear vendor session (logout)
    fun clearVendorSession() {
        _vendorId = null
        _vendorName = null
        _vendorEmail = null
    }
    
    // Clear user session (logout)
    fun clearUserSession() {
        _userId = null
        _userName = null
        _userEmail = null
        _userRole = null
    }
    
    // Clear all sessions
    fun clearAll() {
        clearVendorSession()
        clearUserSession()
    }
}
