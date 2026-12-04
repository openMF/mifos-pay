/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.repositoryImpl

import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ForkPasscodeAdapterImplTest {
    private val plain = FakeSettings()
    private val secure = FakeSettings()
    private val adapter = ForkPasscodeAdapterImpl(settings = plain, secureSettings = secure)

    @Test
    fun `saved passcode goes to the secure store only`() {
        adapter.savePasscode("1234")

        assertEquals("1234", secure.getStringOrNull(PASSCODE_STORAGE_KEY))
        assertFalse(plain.hasKey(PASSCODE_STORAGE_KEY))
        assertEquals("1234", adapter.loadPasscode())
    }

    @Test
    fun `a legacy passcode is copied and its plaintext kept for the session`() {
        plain.putString(PASSCODE_STORAGE_KEY, "4321")

        assertEquals("4321", adapter.loadPasscode())
        assertEquals("4321", adapter.loadPasscode())
        assertEquals("4321", secure.getStringOrNull(PASSCODE_STORAGE_KEY))
        assertEquals("4321", plain.getStringOrNull(PASSCODE_STORAGE_KEY))
    }

    @Test
    fun `the plaintext copy is removed on the next launch`() {
        plain.putString(PASSCODE_STORAGE_KEY, "4321")
        adapter.loadPasscode()

        val nextLaunch = ForkPasscodeAdapterImpl(settings = plain, secureSettings = secure)

        assertEquals("4321", nextLaunch.loadPasscode())
        assertFalse(plain.hasKey(PASSCODE_STORAGE_KEY))
    }

    @Test
    fun `a legacy passcode survives when the secure store did not persist it`() {
        plain.putString(PASSCODE_STORAGE_KEY, "4321")
        adapter.loadPasscode()

        val nextLaunch = ForkPasscodeAdapterImpl(settings = plain, secureSettings = FakeSettings())

        assertEquals("4321", nextLaunch.loadPasscode())
    }

    @Test
    fun `saving a new passcode after migration removes the plaintext copy`() {
        plain.putString(PASSCODE_STORAGE_KEY, "4321")
        adapter.loadPasscode()

        adapter.savePasscode("9999")

        assertFalse(plain.hasKey(PASSCODE_STORAGE_KEY))
        assertEquals("9999", adapter.loadPasscode())
    }

    @Test
    fun `delete clears both stores`() {
        plain.putString(PASSCODE_STORAGE_KEY, "1111")
        secure.putString(PASSCODE_STORAGE_KEY, "2222")

        adapter.deletePasscode()

        assertNull(adapter.loadPasscode())
        assertFalse(plain.hasKey(PASSCODE_STORAGE_KEY))
        assertFalse(secure.hasKey(PASSCODE_STORAGE_KEY))
    }

    @Test
    fun `blank or absent passcode reads as null`() {
        assertNull(adapter.loadPasscode())
        secure.putString(PASSCODE_STORAGE_KEY, "")
        assertNull(adapter.loadPasscode())
    }
}

private class FakeSettings : Settings {
    private val map = mutableMapOf<String, Any>()
    override val keys: Set<String> get() = map.keys.toSet()
    override val size: Int get() = map.size
    override fun clear() = map.clear()
    override fun remove(key: String) {
        map.remove(key)
    }
    override fun hasKey(key: String): Boolean = key in map
    override fun putInt(key: String, value: Int) {
        map[key] = value
    }
    override fun getInt(key: String, defaultValue: Int): Int = getIntOrNull(key) ?: defaultValue
    override fun getIntOrNull(key: String): Int? = map[key] as? Int
    override fun putLong(key: String, value: Long) {
        map[key] = value
    }
    override fun getLong(key: String, defaultValue: Long): Long = getLongOrNull(key) ?: defaultValue
    override fun getLongOrNull(key: String): Long? = map[key] as? Long
    override fun putString(key: String, value: String) {
        map[key] = value
    }
    override fun getString(key: String, defaultValue: String): String = getStringOrNull(key) ?: defaultValue
    override fun getStringOrNull(key: String): String? = map[key] as? String
    override fun putFloat(key: String, value: Float) {
        map[key] = value
    }
    override fun getFloat(key: String, defaultValue: Float): Float = getFloatOrNull(key) ?: defaultValue
    override fun getFloatOrNull(key: String): Float? = map[key] as? Float
    override fun putDouble(key: String, value: Double) {
        map[key] = value
    }
    override fun getDouble(key: String, defaultValue: Double): Double = getDoubleOrNull(key) ?: defaultValue
    override fun getDoubleOrNull(key: String): Double? = map[key] as? Double
    override fun putBoolean(key: String, value: Boolean) {
        map[key] = value
    }
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = getBooleanOrNull(key) ?: defaultValue
    override fun getBooleanOrNull(key: String): Boolean? = map[key] as? Boolean
}
