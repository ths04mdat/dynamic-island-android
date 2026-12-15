package com.oppo.dynamicisland

import com.oppo.dynamicisland.core.model.VnServiceKind
import com.oppo.dynamicisland.providers.notification.OtpNotificationParser
import com.oppo.dynamicisland.providers.notification.VnLiveActivityParser
import com.oppo.dynamicisland.service.BankingAutomationReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Gate3VnFeaturesTest {

    @Test
    fun vnLiveActivityParser_extractsGrabXanhSmBeShopeeFoodAndFiltersPromos() {
        // GrabCar with plate & ETA
        val grab = VnLiveActivityParser.parseNotification(
            pkg = "com.grabtaxi.passenger",
            title = "Tài xế đang đến trong 4 phút",
            text = "Nguyễn Văn A • 51G-123.45 • VinFast VF5",
            isOngoing = true
        )
        assertNotNull(grab)
        assertEquals(VnServiceKind.RIDE_HAILING, grab!!.serviceKind)
        assertEquals("Grab", grab.providerName)
        assertEquals("51G-123.45", grab.plateNumber)
        assertEquals("4p", grab.etaText)

        // Xanh SM ride with 59X3 plate
        val xanh = VnLiveActivityParser.parseNotification(
            pkg = "com.gsm.customer",
            title = "Xanh SM đang tới điểm đón",
            text = "Biển số 59X3-456.78 • 3 phút",
            isOngoing = true
        )
        assertNotNull(xanh)
        assertEquals("Xanh SM", xanh!!.providerName)
        assertEquals("59X3-456.78", xanh.plateNumber)
        assertEquals("3p", xanh.etaText)

        // ShopeeFood active delivery
        val sf = VnLiveActivityParser.parseNotification(
            pkg = "com.foody.vn.activity",
            title = "Tài xế đang giao món cho bạn",
            text = "Dự kiến 12:25",
            isOngoing = true
        )
        assertNotNull(sf)
        assertEquals(VnServiceKind.FOOD_DELIVERY, sf!!.serviceKind)
        assertEquals("ShopeeFood", sf.providerName)
        assertEquals("12:25", sf.etaText)

        // Promotional voucher MUST be ignored
        val promo = VnLiveActivityParser.parseNotification(
            pkg = "com.grabtaxi.passenger",
            title = "Ưu đãi GrabFood hôm nay",
            text = "Nhập mã giảm 50k cho đơn đầu tiên!",
            isOngoing = false
        )
        assertNull("Promotional notification must never become a Live Activity", promo)

        // Completed trip MUST be ignored
        val completed = VnLiveActivityParser.parseNotification(
            pkg = "com.gsm.customer",
            title = "Chuyến đi đã kết thúc",
            text = "Hãy đánh giá tài xế 5 sao",
            isOngoing = false
        )
        assertNull("Completed trip must not trigger Live Activity", completed)
    }

    @Test
    fun otpParser_extractsTrueOtpAndRejectsPricesOrPlainMessages() {
        // Vietnamese bank OTP with money amount nearby
        val bankOtp = OtpNotificationParser.extractOtp(
            title = "VietinBank iPay",
            text = "Ma xac thuc OTP cho giao dich 500000 VND la 839201. Hieu luc trong 60 giay.",
            appName = "iPay"
        )
        assertNotNull(bankOtp)
        assertEquals("839201", bankOtp!!.code)

        // English verification code
        val enOtp = OtpNotificationParser.extractOtp(
            title = "Google",
            text = "Your verification code is 492817. Do not share it.",
            appName = "Messages"
        )
        assertNotNull(enOtp)
        assertEquals("492817", enOtp!!.code)

        // Balance update without OTP keyword MUST return null
        val balance = OtpNotificationParser.extractOtp(
            title = "Techcombank",
            text = "Tai khoan 1903847562 bien dong -125000 VND luc 11:30",
            appName = "Techcombank"
        )
        assertNull("Bank balance alert without OTP keyword must not match", balance)
    }

    @Test
    fun bankingAutomationReceiver_enforcesOptInAndTokenValidation() {
        assertFalse(BankingAutomationReceiver.shouldAcceptAutomationCommand(false, "ABCD1234", "ABCD1234"))
        assertFalse(BankingAutomationReceiver.shouldAcceptAutomationCommand(true, "", ""))
        assertFalse(BankingAutomationReceiver.shouldAcceptAutomationCommand(true, "ABCD1234", "WRONG"))
        assertTrue(BankingAutomationReceiver.shouldAcceptAutomationCommand(true, "ABCD1234", "ABCD1234"))

        assertEquals(true, BankingAutomationReceiver.parsePausedExtra(true, null))
        assertEquals(false, BankingAutomationReceiver.parsePausedExtra(null, "false"))
        assertEquals(true, BankingAutomationReceiver.parsePausedExtra(null, "pause"))
        assertNull(BankingAutomationReceiver.parsePausedExtra(null, "invalid"))
    }
}
