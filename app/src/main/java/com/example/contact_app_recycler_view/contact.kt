package com.example.contact_app_recycler_view

import android.os.Parcel
import android.os.Parcelable

data class Contact(
    var name: String,
    var phone: String,
    var profilePictureUri: String? = null  // Optional profile picture
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeString(phone)
        parcel.writeString(profilePictureUri)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Contact> {
        override fun createFromParcel(parcel: Parcel) = Contact(parcel)
        override fun newArray(size: Int) = arrayOfNulls<Contact>(size)
    }
}

