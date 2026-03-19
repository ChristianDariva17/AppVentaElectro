package com.example.proyectologin.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectologin.CartAdapter
import com.example.proyectologin.databinding.ActivityCartBinding
import com.example.proyectologin.utils.SessionManager
import com.example.proyectologin.viewmodel.CartViewModel

class CartActivity : BaseActivity() {

    private lateinit var binding: ActivityCartBinding
    private val viewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvCart.layoutManager = LinearLayoutManager(this)

        val username = SessionManager(this).getUsername()

        var currentTotal  = 0.0
        var currentDetail = ""

        viewModel.cartItems.observe(this) { items ->
            if (items.isEmpty()) {
                binding.llEmptyCart.visibility = View.VISIBLE
                binding.rvCart.visibility      = View.GONE
                binding.btnCheckout.isEnabled  = false
            } else {
                binding.llEmptyCart.visibility = View.GONE
                binding.rvCart.visibility      = View.VISIBLE
                binding.btnCheckout.isEnabled  = true

                // Construir detalle de productos para la venta
                currentDetail = items.joinToString(", ") { "${it.productName} x${it.quantity}" }

                binding.rvCart.adapter = CartAdapter(items) { cartItem ->
                    viewModel.removeFromCart(cartItem)
                }
            }
        }

        viewModel.cartCount.observe(this) { count ->
            binding.tvTotalItems.text = "${count ?: 0} items"
        }

        viewModel.cartTotal.observe(this) { total ->
            currentTotal = total ?: 0.0
            binding.tvTotal.text = "Total: S/ %.2f".format(currentTotal)
        }

        // ← Lanzar PaymentActivity en lugar de hacer checkout directo
        binding.btnCheckout.setOnClickListener {
            val intent = Intent(this, PaymentActivity::class.java).apply {
                putExtra("TOTAL",    currentTotal)
                putExtra("DETAIL",   currentDetail)
                putExtra("USERNAME", username)
            }
            startActivity(intent)
        }

        binding.btnBack.setOnClickListener { finish() }
    }
}
