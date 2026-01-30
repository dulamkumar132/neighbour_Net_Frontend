package com.example.neighbournet.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.neighbournet.ui.amenities.AmenityBookingScreen
import com.example.neighbournet.ui.amenities.BookAmenitiesScreen
import com.example.neighbournet.ui.amenities.MyBookingsScreen
import com.example.neighbournet.ui.announcements.AnnouncementsScreen
import com.example.neighbournet.ui.auth.*
import com.example.neighbournet.ui.chat.PrivateChatScreen
import com.example.neighbournet.ui.complaints.ComplaintDetailsScreen
import com.example.neighbournet.ui.complaints.RegisterComplaintScreen
import com.example.neighbournet.ui.complaints.TrackComplaintsScreen
import com.example.neighbournet.ui.dashboard.DashboardScreen
import com.example.neighbournet.ui.events.CreateEventScreen
import com.example.neighbournet.ui.events.EventDetailsScreen
import com.example.neighbournet.ui.events.EventsScreen
import com.example.neighbournet.ui.help.HelpDetailsScreen
import com.example.neighbournet.ui.help.RequestHelpScreen
import com.example.neighbournet.ui.items.BorrowItemScreen
import com.example.neighbournet.ui.items.ShareItemsScreen
import com.example.neighbournet.ui.polls.ActivePollsScreen
import com.example.neighbournet.ui.polls.CreatePollScreen
import com.example.neighbournet.ui.profile.ProfileScreen
import com.example.neighbournet.ui.search.SearchScreen
import com.example.neighbournet.ui.skills.SkillRequestScreen
import com.example.neighbournet.ui.skills.SkillSwapScreen
import com.example.neighbournet.ui.sos.SosScreen
import com.example.neighbournet.ui.sos.SosSentScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    userId: Int = 1 // Placeholder for logged-in user
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Welcome.route
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onLoginClick = { navController.navigate(Screen.Login.route) },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onLoginClick = { navController.navigate(Screen.Login.route) }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onSkillSwapClick = { navController.navigate(Screen.SkillSwap.route) },
                onChatClick = { navController.navigate(Screen.Search.route) },
                onSearchClick = { navController.navigate(Screen.Search.route) },
                onAlertsClick = { navController.navigate(Screen.Announcements.route) },
                onShareItemsClick = { navController.navigate(Screen.ShareItems.route) },
                onRequestHelpClick = { navController.navigate(Screen.RequestHelp.route) },
                onEventsClick = { navController.navigate(Screen.Events.route) },
                onAmenitiesClick = { navController.navigate(Screen.BookAmenities.route) },
                onComplaintsClick = { navController.navigate(Screen.TrackComplaints.route) }, 
                onPollsClick = { navController.navigate(Screen.ActivePolls.route) },
                onSosClick = { navController.navigate(Screen.Sos.route) }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                },
                onMyBookingsClick = { navController.navigate(Screen.MyBookings.route) },
                onHomeClick = { navController.navigate(Screen.Dashboard.route) },
                onChatClick = { navController.navigate(Screen.Search.route) },
                onAlertsClick = { navController.navigate(Screen.Announcements.route) }
            )
        }
        composable(Screen.Sos.route) {
            SosScreen(
                onBackClick = { navController.popBackStack() },
                onSosSent = { navController.navigate(Screen.SosSent.route) }
            )
        }
        composable(Screen.SosSent.route) {
            SosSentScreen(
                onDismiss = { 
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Search.route) {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onChatItemClick = { navController.navigate(Screen.Chat.route) }
            )
        }
        composable(Screen.Announcements.route) {
            AnnouncementsScreen(
                onBackClick = { navController.popBackStack() },
                onHomeClick = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onChatClick = { navController.navigate(Screen.Search.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.SkillSwap.route) { backStackEntry ->
            val shouldRefresh by backStackEntry.savedStateHandle
                .getLiveData<Boolean>("shouldRefreshSkills")
                .observeAsState(initial = false)

            SkillSwapScreen(
                userId = userId.toString(),
                shouldRefresh = shouldRefresh ?: false,
                onBackClick = { navController.popBackStack() },
                onRequestClick = { navController.navigate(Screen.SkillRequest.route) },
                onMessageClick = { receiverId ->
                    navController.navigate(Screen.PrivateChat.createRoute(receiverId))
                },
                onRefreshed = {
                    backStackEntry.savedStateHandle["shouldRefreshSkills"] = false
                }
            )
        }
        composable(Screen.SkillRequest.route) {
            SkillRequestScreen(
                userId = userId,
                onBackClick = { 
                    navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshSkills", true)
                    navController.popBackStack()
                }
            )
        }
        composable(
            Screen.PrivateChat.route,
            arguments = listOf(navArgument("receiverId") { type = NavType.IntType })
        ) {
            val receiverId = it.arguments?.getInt("receiverId") ?: 0
            PrivateChatScreen(
                senderId = userId,
                receiverId = receiverId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.ShareItems.route) {
            ShareItemsScreen(
                userId = userId,
                onBackClick = { navController.popBackStack() },
                onItemClick = { itemId ->
                    navController.navigate(Screen.BorrowItem.createRoute(itemId))
                }
            )
        }
        composable(
            Screen.BorrowItem.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) {
            val itemId = it.arguments?.getInt("itemId") ?: 0
            BorrowItemScreen(
                itemId = itemId,
                borrowerId = userId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.RequestHelp.route) { backStackEntry ->
            val shouldRefresh by backStackEntry.savedStateHandle
                .getLiveData<Boolean>("shouldRefreshHelp")
                .observeAsState(initial = false)

            RequestHelpScreen(
                userId = userId,
                shouldRefresh = shouldRefresh ?: false,
                onBackClick = { navController.popBackStack() },
                onDetailsClick = { requestId ->
                    navController.navigate(Screen.HelpDetails.createRoute(requestId))
                },
                onRefreshed = {
                    backStackEntry.savedStateHandle["shouldRefreshHelp"] = false
                }
            )
        }
        composable(
            Screen.HelpDetails.route,
            arguments = listOf(navArgument("requestId") { type = NavType.IntType })
        ) {
            val requestId = it.arguments?.getInt("requestId") ?: 0
            HelpDetailsScreen(
                requestId = requestId,
                userId = userId,
                onBackClick = { 
                    navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshHelp", true)
                    navController.popBackStack() 
                }
            )
        }

        // --- Complaint Screens ---
        composable(Screen.TrackComplaints.route) {
            TrackComplaintsScreen(
                onBackClick = { navController.popBackStack() },
                onRegisterClick = { navController.navigate(Screen.RegisterComplaint.route) },
                onComplaintClick = { complaintId ->
                    navController.navigate(Screen.ComplaintDetails.createRoute(complaintId))
                }
            )
        }
        composable(Screen.RegisterComplaint.route) {
            RegisterComplaintScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitClick = { 
                    navController.popBackStack() 
                }
            )
        }
        composable(
            Screen.ComplaintDetails.route,
            arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
        ) {
            val complaintId = it.arguments?.getString("complaintId") ?: ""
            ComplaintDetailsScreen(
                complaintId = complaintId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // --- Amenities Screens ---
        composable(Screen.BookAmenities.route) {
            BookAmenitiesScreen(
                onBackClick = { navController.popBackStack() },
                onBookClick = { amenityName ->
                    navController.navigate(Screen.AmenityBooking.createRoute(amenityName))
                }
            )
        }
        composable(
            Screen.AmenityBooking.route,
            arguments = listOf(navArgument("amenityName") { type = NavType.StringType })
        ) {
            val amenityName = it.arguments?.getString("amenityName") ?: ""
            AmenityBookingScreen(
                userId = userId,
                amenityName = amenityName,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.MyBookings.route) {
            MyBookingsScreen(
                userId = userId, 
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // --- Event Screens ---
        composable(Screen.Events.route) { backStackEntry ->
            val shouldRefresh by backStackEntry.savedStateHandle.getLiveData<Boolean>("shouldRefreshEvents").observeAsState(false)

            EventsScreen(
                shouldRefresh = shouldRefresh ?: false,
                onBackClick = { navController.popBackStack() },
                onCreateClick = { navController.navigate(Screen.CreateEvent.route) },
                onEventClick = { eventId ->
                    navController.navigate(Screen.EventDetails.createRoute(eventId))
                },
                onRefreshed = {
                    backStackEntry.savedStateHandle["shouldRefreshEvents"] = false
                }
            )
        }
        composable(Screen.CreateEvent.route) {
            CreateEventScreen(
                userId = userId,
                onBackClick = { 
                    navController.previousBackStackEntry?.savedStateHandle?.set("shouldRefreshEvents", true)
                    navController.popBackStack() 
                }
            )
        }
        composable(
            Screen.EventDetails.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
        ) {
            val eventId = it.arguments?.getInt("eventId") ?: 0
            EventDetailsScreen(
                eventId = eventId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // --- Polls Screens ---
        composable(Screen.ActivePolls.route) {
            ActivePollsScreen(
                onBackClick = { navController.popBackStack() },
                onCreatePollClick = { navController.navigate(Screen.CreatePoll.route) }
            )
        }
        composable(Screen.CreatePoll.route) {
            CreatePollScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // --- Placeholder Screens ---
        composable(Screen.VisitorManagement.route) {
            PlaceholderScreen(title = "Visitor Management", onBackClick = { navController.popBackStack() })
        }
        composable(Screen.MaintenancePayments.route) {
            PlaceholderScreen(title = "Maintenance Payments", onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Chat.route) {
            PlaceholderScreen(title = "Chat", onBackClick = { navController.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceholderScreen(title: String, onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Text("$title Screen")
        }
    }
}
