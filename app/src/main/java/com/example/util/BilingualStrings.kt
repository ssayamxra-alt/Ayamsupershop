package com.example.util

import com.example.data.model.AmcContractStatus
import com.example.data.model.AppLang
import com.example.data.model.BookingCategory
import com.example.data.model.BookingStatus
import com.example.data.model.BuyingFromSource
import com.example.data.model.ColdStorageChamberType
import com.example.data.model.ConnectionStatus
import com.example.data.model.DeliveryStatus
import com.example.data.model.HardwareInterface
import com.example.data.model.HardwareType
import com.example.data.model.ItemCategory
import com.example.data.model.MeasureUnit
import com.example.data.model.PaymentMode
import com.example.data.model.PrintPageSize
import com.example.data.model.PrintPaperCategory
import com.example.data.model.ProduceStatus
import com.example.data.model.TimeSlot
import com.example.data.model.TransactionType
import com.example.data.model.UserRole
import com.example.data.model.VehicleSubType

object S {
    fun t(lang: AppLang, en: String, hi: String): String = if (lang == AppLang.EN) en else hi

    const val BUSINESS_NAME_EN = "AYAM SUPER SHOP AND SERVICE CENTRE MAHULI CHAUK"
    const val BUSINESS_NAME_HI = "अयम सुपर शॉप एंड सर्विस सेंटर महुली चौक"
    const val BUSINESS_ADDR_EN = "MAHULI CHAUK, PIN Code: 497225"
    const val BUSINESS_ADDR_HI = "महुली चौक, पिन कोड: 497225"
    const val BUSINESS_MOBILE = "9340232886"

    fun businessName(lang: AppLang) = t(lang, BUSINESS_NAME_EN, BUSINESS_NAME_HI)
    fun businessAddress(lang: AppLang) = t(lang, BUSINESS_ADDR_EN, BUSINESS_ADDR_HI)

    fun role(lang: AppLang, r: UserRole) = t(lang, r.labelEn, r.labelHi)
    fun category(lang: AppLang, c: ItemCategory) = t(lang, c.labelEn, c.labelHi)
    fun unit(lang: AppLang, u: MeasureUnit) = t(lang, u.labelEn, u.labelHi)
    fun buyingSource(lang: AppLang, bs: BuyingFromSource) = t(lang, bs.labelEn, bs.labelHi)
    fun payment(lang: AppLang, p: PaymentMode) = t(lang, p.labelEn, p.labelHi)
    fun txType(lang: AppLang, tx: TransactionType) = t(lang, tx.labelEn, tx.labelHi)
    fun deliveryStatus(lang: AppLang, d: DeliveryStatus) = t(lang, d.labelEn, d.labelHi)
    fun bookingCat(lang: AppLang, b: BookingCategory) = t(lang, b.labelEn, b.labelHi)
    fun coldStorageChamber(lang: AppLang, c: ColdStorageChamberType) = t(lang, c.labelEn, c.labelHi)
    fun vehicleSub(lang: AppLang, v: VehicleSubType) = t(lang, v.labelEn, v.labelHi)
    fun timeSlot(lang: AppLang, ts: TimeSlot) = t(lang, ts.labelEn, ts.labelHi)
    fun bookingStatus(lang: AppLang, bs: BookingStatus) = t(lang, bs.labelEn, bs.labelHi)
    fun produceStatus(lang: AppLang, ps: ProduceStatus) = t(lang, ps.labelEn, ps.labelHi)
    fun amcStatus(lang: AppLang, status: AmcContractStatus) = t(lang, status.labelEn, status.labelHi)
    fun hwType(lang: AppLang, ht: HardwareType) = t(lang, ht.labelEn, ht.labelHi)
    fun hwIface(lang: AppLang, hi: HardwareInterface) = t(lang, hi.labelEn, hi.labelHi)
    fun connStatus(lang: AppLang, cs: ConnectionStatus) = t(lang, cs.labelEn, cs.labelHi)
    fun paperCategory(lang: AppLang, c: PrintPaperCategory) = t(lang, c.labelEn, c.labelHi)
    fun pageSize(lang: AppLang, p: PrintPageSize) = t(lang, p.labelEn, p.labelHi)

    fun formatCurrency(amount: Double): String = "₹%.2f".format(amount)
}
