package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: CinemaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentSubscription by viewModel.subscription.collectAsState()
    val appliedCoupon by viewModel.appliedCouponCode.collectAsState()
    val discountPercent by viewModel.discountPercentage.collectAsState()

    var selectedPlan by remember { mutableStateOf("Monthly") } // Monthly, Yearly, Daily
    var selectedPaymentMethod by remember { mutableStateOf("Stripe") } // Stripe, PayPal, Flutterwave, MTN, Airtel
    var couponInput by remember { mutableStateOf("") }
    
    var isCheckingOut by remember { mutableStateOf(false) }
    var checkoutSuccess by remember { mutableStateOf(false) }

    // Constants for pricing
    val basePrice = when (selectedPlan) {
        "Daily" -> 0.99
        "Yearly" -> 79.99
        else -> 9.99 // Monthly
    }

    val finalPrice = if (discountPercent > 0) {
        basePrice * (1.0 - (discountPercent / 100.0))
    } else {
        basePrice
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "KACINEMA Premium",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            text = "Unlock limitless access to premium blockbusters, series, Swahili cinema, Swahili dubs, and offline viewing.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 20.dp)
        )

        // Active subscription overview
        if (currentSubscription != null && currentSubscription!!.isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(PrimaryRed, Color(0xFF6B0409))))
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = "Active", tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Active Subscription", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Plan: ${currentSubscription!!.planName}", color = Color.White, fontSize = 14.sp)
                    Text("Payment Provider: ${currentSubscription!!.paymentMethod}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Text("Expires in: ${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date(currentSubscription!!.expireTime))}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.cancelActiveSubscription() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Cancel Subscription", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        // --- SELECT PLAN CARDS ---
        Text("1. Choose Your Streaming Plan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlanCard(
                name = "Daily",
                price = "$0.99",
                benefits = "24h Pass\nHD streams",
                isSelected = selectedPlan == "Daily",
                modifier = Modifier.weight(1f),
                onSelect = { selectedPlan = "Daily" }
            )

            PlanCard(
                name = "Monthly",
                price = "$9.99",
                benefits = "Full HD\n1 Screen",
                isSelected = selectedPlan == "Monthly",
                modifier = Modifier.weight(1f),
                onSelect = { selectedPlan = "Monthly" }
            )

            PlanCard(
                name = "Yearly",
                price = "$79.99",
                benefits = "4K / HDR\n4 Screens\nOffline DL",
                isSelected = selectedPlan == "Yearly",
                modifier = Modifier.weight(1f),
                onSelect = { selectedPlan = "Yearly" }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- COUPON INPUT ---
        Text("Apply Coupon Code", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = couponInput,
                onValueChange = { couponInput = it },
                placeholder = { Text("e.g. KACINEMA20", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryRed,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier.weight(1f).testTag("coupon_code_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (viewModel.applyCoupon(couponInput)) {
                        Toast.makeText(context, "Coupon Applied! ${discountPercent}% discount", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Invalid Coupon Code", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed),
                modifier = Modifier.height(50.dp).testTag("apply_coupon_btn")
            ) {
                Text("Apply", color = Color.White)
            }
        }

        if (appliedCoupon != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Active Promo: $appliedCoupon (${discountPercent}% Off)", color = ElectricGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Remove", color = PrimaryRed, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { viewModel.clearCoupon(); couponInput = "" })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- PAYMENT OPTION SELECTOR ---
        Text("2. Select Your Secure Payment Method", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val paymentMethods = listOf(
                "Stripe" to "Stripe Checkout (Credit Card)",
                "PayPal" to "PayPal Secure Account",
                "Flutterwave" to "Flutterwave (Webpay)",
                "MTN" to "MTN Mobile Money",
                "Airtel" to "Airtel Money Mobile Wallet"
            )

            paymentMethods.forEach { (code, name) ->
                val isSelected = selectedPaymentMethod == code
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.02f))
                        .border(1.dp, if (isSelected) PrimaryRed else Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .clickable { selectedPaymentMethod = code }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (code) {
                                "Stripe" -> Icons.Filled.CreditCard
                                "PayPal" -> Icons.Filled.AccountBalanceWallet
                                "Flutterwave" -> Icons.Filled.Payment
                                else -> Icons.Filled.PhoneAndroid
                            },
                            contentDescription = code,
                            tint = if (isSelected) PrimaryRed else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(name, color = Color.White, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedPaymentMethod = code },
                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryRed)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // --- ORDER SUMMARY & CHECKOUT ---
        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Text("Order Summary", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$selectedPlan Plan Base Price:", color = TextMuted, fontSize = 13.sp)
                Text(String.format("$%.2f", basePrice), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            if (discountPercent > 0) {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Coupon Discount ($discountPercent%):", color = ElectricGold, fontSize = 13.sp)
                    Text(String.format("-$%.2f", basePrice * (discountPercent / 100.0)), color = ElectricGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Divider(color = BorderColor, modifier = Modifier.padding(vertical = 10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total Price Due:", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(String.format("$%.2f", finalPrice), color = PrimaryRed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (isCheckingOut) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryRed)
                }
            } else {
                GlowingGradientButton(
                    text = "Confirm & Pay with $selectedPaymentMethod",
                    onClick = {
                        isCheckingOut = true
                        viewModel.subscribe(selectedPlan, finalPrice, selectedPaymentMethod)
                        
                        // Fake delayed progress feedback for Stripe/MoMo payments
                        kotlin.concurrent.thread {
                            Thread.sleep(2500)
                            isCheckingOut = false
                            checkoutSuccess = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("checkout_confirm_btn")
                )
            }
        }

        // Checkout success pop up alert dialog
        if (checkoutSuccess) {
            AlertDialog(
                onDismissRequest = { checkoutSuccess = false },
                title = { Text("Payment Confirmed! 🎉", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "Transaction completed securely via $selectedPaymentMethod. Premium content, 1080p stream bandwidth, and offline download capabilities are now fully unlocked!",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { checkoutSuccess = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)
                    ) {
                        Text("Let's Stream", color = Color.White)
                    }
                },
                containerColor = CharcoalSlate
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun PlanCard(
    name: String,
    price: String,
    benefits: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.02f))
            .border(1.dp, if (isSelected) PrimaryRed else Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .clickable { onSelect() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name, color = if (isSelected) PrimaryRed else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(price, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = benefits,
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
    }
}
