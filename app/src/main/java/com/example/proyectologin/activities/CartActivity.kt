package com.example.proyectologin.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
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

        // Obtener username de la sesión activa
        val username = SessionManager(this).getUsername()

        viewModel.cartItems.observe(this) { items ->
            if (items.isEmpty()) {
                binding.llEmptyCart.visibility = View.VISIBLE
                binding.rvCart.visibility = View.GONE
                binding.btnCheckout.isEnabled = false
            } else {
                binding.llEmptyCart.visibility = View.GONE
                binding.rvCart.visibility = View.VISIBLE
                binding.btnCheckout.isEnabled = true
                binding.rvCart.adapter = CartAdapter(items) { cartItem ->
                    viewModel.removeFromCart(cartItem)
                }
            }
        }

        viewModel.cartCount.observe(this) { count ->
            binding.tvTotalItems.text = "${count ?: 0} items"
        }

        viewModel.cartTotal.observe(this) { total ->
            binding.tvTotal.text = "Total: S/ %.2f".format(total ?: 0.0)
        }

        // Observar resultado del checkout
        viewModel.checkoutResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "¡Compra realizada con éxito!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Error al guardar la venta.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCheckout.setOnClickListener {
            viewModel.checkout(username) // ← Guarda la venta y limpia el carrito
        }

        binding.btnBack.setOnClickListener { finish() }
    }
}
