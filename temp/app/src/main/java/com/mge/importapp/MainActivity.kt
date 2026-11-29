package com.mge.importapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Purple = Color(0xFF4C16A8)
private val PurpleLight = Color(0xFFEDE4FF)
private val Orange = Color(0xFFFF6A00)
private val Red = Color(0xFFD92020)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MgeImportApp() }
    }
}

data class Variant(
    val name: String,
    val color: String,
    val price: Double,
    val quantity: Int = 0
)

data class ImportedProduct(
    val title: String,
    val source: String,
    val link: String,
    val variants: List<Variant>
)


@Composable
fun MgeImportApp() {
    var productTitle by remember { mutableStateOf("") }
    var productLink by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("1688") }
    var variants by remember { mutableStateOf(listOf(Variant("Classique", "Noir", 8.5, 50), Variant("Avec bouton", "Rouge", 12.0, 30), Variant("Avec afficheur", "Bleu", 22.0, 20))) }
    var products by remember { mutableStateOf(listOf(ImportedProduct("Accélérateur trottinette", "1688", "", variants))) }
    var showAdd by remember { mutableStateOf(false) }
    var newVariantName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newQty by remember { mutableStateOf("0") }

    val total = products.flatMap { it.variants }.sumOf { it.price * it.quantity }
    val totalQty = products.flatMap { it.variants }.sumOf { it.quantity }
    val count = products.sumOf { it.variants.size }

    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, secondary = Orange)) {
        Scaffold(containerColor = Color(0xFFF7F5FC)) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Header()
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text("Ajouter un produit", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Purple)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(productLink, { productLink = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Lien du produit 1688") }, placeholder = { Text("Coller le lien du produit…") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(productTitle, { productTitle = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nom / description (facultatif)") }, singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { source = "1688" }, colors = ButtonDefaults.buttonColors(containerColor = if(source == "1688") Purple else PurpleLight, contentColor = if(source == "1688") Color.White else Purple), modifier = Modifier.weight(1f)) { Text("1688") }
                            Button(onClick = { source = "Alibaba" }, colors = ButtonDefaults.buttonColors(containerColor = if(source == "Alibaba") Purple else PurpleLight, contentColor = if(source == "Alibaba") Color.White else Purple), modifier = Modifier.weight(1f)) { Text("Alibaba") }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Note : V1 utilise une saisie manuelle des variantes. L’extraction automatique depuis 1688 sera ajoutée dans une étape suivante (les sites peuvent bloquer l’accès direct).", color = Color(0xFF555166), fontSize = 12.sp)
                    }
                    item { SummaryCard(count, totalQty, total) }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Variantes / options", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            TextButton(onClick = { showAdd = true }) { Text("+ Ajouter") }
                        }
                    }
                    itemsIndexed(variants) { index, v ->
                        VariantCard(v, onMinus = { variants = variants.toMutableList().also { list -> list[index] = list[index].copy(quantity = (list[index].quantity - 1).coerceAtLeast(0) } }, onPlus = { variants = variants.toMutableList().also { list -> list[index] = list[index].copy(quantity = list[index].quantity + 1) } }, onDelete = { variants = variants.filterIndexed { i, _ -> i != index } })
                    }
                    item {
                        Button(onClick = {
                            val p = ImportedProduct(productTitle.ifBlank { "Produit ${products.size + 1}" }, source, productLink, variants)
                            products = products + p
                            productTitle = ""; productLink = ""; variants = emptyList()
                        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Purple), shape = RoundedCornerShape(14.dp)) { Text("Enregistrer dans la liste d’achat", modifier = Modifier.padding(vertical = 6.dp)) }
                    }
                    item { Text("Produits enregistrés : ${products.size}", color = Purple, fontWeight = FontWeight.Bold) }
                    items(products) { p ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(p.title, fontWeight = FontWeight.Bold)
                                Text("Source : ${p.source}", fontSize = 12.sp, color = Color.Gray)
                                p.variants.forEach { v -> Text("• ${v.name} / ${v.color} — ¥${money(v.price)} × ${v.quantity} = ¥${money(v.price*v.quantity)}", fontSize = 13.sp) }
                            }
                        }
                    }
                }
            }
        }
        if (showAdd) AlertDialog(onDismissRequest = { showAdd = false }, title = { Text("Ajouter une variante") }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(newVariantName, { newVariantName = it }, label = { Text("Type / modèle") }, singleLine = true)
                OutlinedTextField(newColor, { newColor = it }, label = { Text("Couleur / option") }, singleLine = true)
                OutlinedTextField(newPrice, { newPrice = it }, label = { Text("Prix CNY") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(newQty, { newQty = it }, label = { Text("Quantité souhaitée") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        }, confirmButton = { Button(onClick = {
            val price = newPrice.toDoubleOrNull() ?: 0.0
            val qty = newQty.toIntOrNull() ?: 0
            variants = variants + Variant(newVariantName.ifBlank { "Variante" }, newColor.ifBlank { "—" }, price, qty)
            newVariantName = ""; newColor = ""; newPrice = ""; newQty = "0"; showAdd = false
        }) { Text("Ajouter") } }, dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Annuler") } })
    }
}


@Composable
fun Header() {
    Column(Modifier.fillMaxWidth().background(Purple).padding(18.dp)) {
        Text("MGE", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("IMPORT", color = Color(0xFFFF7A00), fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Text("1688 • Alibaba  |  Gestion des achats", color = Color.White.copy(alpha = .85f), fontSize = 12.sp)
    }
}


@Composable
fun SummaryCard(variantCount: Int, quantity: Int, total: Double) {
    Card(colors = CardDefaults.cardColors(containerColor = PurpleLight), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Résumé de la liste", color = Purple, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("Variantes", fontSize = 12.sp); Text("$variantCount", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                Column { Text("Quantité", fontSize = 12.sp); Text("$quantity", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                Column { Text("Total CNY", fontSize = 12.sp); Text("¥${money(total)}", color = Red, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
            }
        }
    }
}


@Composable
fun VariantCard(v: Variant, onMinus: () -> Unit, onPlus: () -> Unit, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(v.name, fontWeight = FontWeight.Bold)
                    Text("Couleur / option : ${v.color}", color = Color.Gray, fontSize = 12.sp)
                    Text("¥${money(v.price)} / unité", color = Red, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onDelete) { Text("Supprimer", color = Color.Gray) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onMinus, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)) { Text("−") }
                    Text("${v.quantity}", fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = onPlus, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)) { Text("+") }
                }
                Text("¥${money(v.price * v.quantity)}", fontWeight = FontWeight.Bold, color = Purple)
            }
        }
    }
}

private fun money(v: Double) = String.format(Locale.US, "%.2f", v)
