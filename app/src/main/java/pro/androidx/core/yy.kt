package pro.androidx.core

import java.util.ArrayList

class yy(str: String?) : Exception(str) {
    @JvmField
    var a: ArrayList<String>? = null

    fun a(): ArrayList<String>? = a

    fun a(list: ArrayList<String>?) {
        a = list
    }
}
