package com.ace.coinrush

// A ledge cooldown per enemy, kept beside the class so the enemy data stays untouched.
private val ledgeCool = java.util.WeakHashMap<Enemy, Float>()

var Enemy.ledgeCd: Float
    get() = ledgeCool[this] ?: 0f
    set(v) {
        ledgeCool[this] = v
    }
