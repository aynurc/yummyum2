package com.example.yummyum

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.yummyum.ui.theme.YummyumTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YummyumTheme {
                RootScreen()
            }
        }
    }
}

// ================= MOCK DATA POPULATOR =================
fun populateMockDataIfNeeded(db: FirebaseFirestore, userId: String) {
    db.collection("recipes").limit(1).get().addOnSuccessListener { snap ->
        if (snap.isEmpty) {
            val mockRecipes = listOf(
                mapOf("title" to "Ev Yapımı Mantı", "category" to "Ana Yemek", "time" to "45 dk", "ingredients" to listOf("un", "kıyma", "yoğurt", "sarımısak"), "instructions" to "1. Hamuru yoğurup açın.\n2. Kıymalı harcı doldurup kapatın.\n3. Haşlayıp sarımsaklı yoğurtla servis edin.", "imageUrl" to "https://images.unsplash.com/photo-1621996346565-e3d5d6281297"),
                mapOf("title" to "Zeytinyağlı Yaprak Sarması", "category" to "Ana Yemek", "time" to "60 dk", "ingredients" to listOf("asma yaprağı", "pirinç", "soğan", "zeytinyağı"), "instructions" to "1. İç harcı hazırlayıp yapraklara sarın.\n2. Tencereye dizip zeytinyağı ve limonla kısık ateşte pişirin.", "imageUrl" to "https://images.unsplash.com/photo-1541544741938-0af808871cc0"),
                mapOf("title" to "Serpme Kahvaltı Tabağı", "category" to "Kahvaltı", "time" to "20 dk", "ingredients" to listOf("yumurta", "peynir", "zeytin", "domates", "ekmek"), "instructions" to "1. Yumurtayı haşlayın.\n2. Peynir ve zeytinleri tabağa dizin.\n3. Taze domates dilimleriyle servis edin.", "imageUrl" to "https://images.unsplash.com/photo-1533089860892-a7c6f0a88666"),
                mapOf("title" to "Mercimek Çorbası", "category" to "Çorba", "time" to "30 dk", "ingredients" to listOf("kırmızı mercimek", "soğan", "patates", "havuç", "tereyağı"), "instructions" to "1. Sebzeleri ve mercimeği haşlayın.\n2. Blenderdan geçirip tereyağlı sosla buluşturun.", "imageUrl" to "https://images.unsplash.com/photo-1547592166-23ac45744acd"),
                mapOf("title" to "Fırında Sebzeli Tavuk", "category" to "Ana Yemek", "time" to "40 dk", "ingredients" to listOf("tavuk", "patates", "biber", "domates", "sıvı yağ"), "instructions" to "1. Tavukları ve sebzeleri doğrayın.\n2. Soslayıp fırın tepsisine dizin ve kızarana kadar pişirin.", "imageUrl" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b")
            )
            mockRecipes.forEach { db.collection("recipes").add(it) }
        }
    }

    db.collection("market").limit(1).get().addOnSuccessListener { snap ->
        if (snap.isEmpty) {
            val mockMarket = listOf(
                mapOf("title" to "Fırında Kaşarlı Köfte", "price" to "160 ₺", "description" to "Ev yapımı salçalı soslu kaşarlı köfte.", "imageUrl" to "https://images.unsplash.com/photo-1555396273-367ea4eb4db5", "sellerEmail" to "ahmet@yummyum.com", "sellerId" to "seller_1", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "El Açması Ev Mantısı", "price" to "180 ₺", "description" to "Bol kıymalı el açması geleneksel mantı.", "imageUrl" to "https://images.unsplash.com/photo-1621996346565-e3d5d6281297", "sellerEmail" to "fatma@yummyum.com", "sellerId" to "seller_2", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Kremalı Mantarlı Makarna", "price" to "140 ₺", "description" to "İtalyan usulü taze kremalı mantarlı penne.", "imageUrl" to "https://images.unsplash.com/photo-1608897013039-887f21d8c804", "sellerEmail" to "burak@yummyum.com", "sellerId" to "seller_3", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Zeytinyağlı Yaprak Sarması", "price" to "120 ₺", "description" to "Ege usulü ekşili zeytinyağlı sarma.", "imageUrl" to "https://images.unsplash.com/photo-1541544741938-0af808871cc0", "sellerEmail" to "ayse@yummyum.com", "sellerId" to "seller_4", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Taze Köy Yumurtası (30'lu)", "price" to "95 ₺", "description" to "Organik gezen tavuk yumurtası.", "imageUrl" to "https://images.unsplash.com/photo-1516448702981-d419363a032d", "sellerEmail" to "mehmet@yummyum.com", "sellerId" to "seller_5", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Fırın Sütlaç", "price" to "60 ₺", "description" to "Üzeri nar gibi kızarmış ev usulü sütlaç.", "imageUrl" to "https://images.unsplash.com/photo-1541781774459-bb2af2f05b55", "sellerEmail" to "zeynep@yummyum.com", "sellerId" to "seller_6", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Ev Yapımı Lahmacun (4'lü)", "price" to "150 ₺", "description" to "Taş fırın kıvamında çıtır lahmacun.", "imageUrl" to "https://images.unsplash.com/photo-1628840042765-356cda07504e", "sellerEmail" to "can@yummyum.com", "sellerId" to "seller_7", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Etli Hünkar Beğendi", "price" to "220 ₺", "description" to "Köz patlıcanlı beğendi yatağında lokum et.", "imageUrl" to "https://images.unsplash.com/photo-1544025162-d76694265947", "sellerEmail" to "hatice@yummyum.com", "sellerId" to "seller_8", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Kuru Fasulye & Pilav", "price" to "110 ₺", "description" to "İspir fasulyesi ve tereyağlı pirinç pilavı.", "imageUrl" to "https://images.unsplash.com/photo-1585238342024-78d387f4a707", "sellerEmail" to "cem@yummyum.com", "sellerId" to "seller_9", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Çikolatalı Ev Pastası", "price" to "200 ₺", "description" to "Bol çikolatalı doğum günü/kutlama pastası.", "imageUrl" to "https://images.unsplash.com/photo-1578985545062-69928b1d9587", "sellerEmail" to "elif@yummyum.com", "sellerId" to "seller_10", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Zeytinyağlı Enginar", "price" to "130 ₺", "description" to "Portakallı taze garnitürlü enginar dolması.", "imageUrl" to "https://images.unsplash.com/photo-1540420773420-3366772f4999", "sellerEmail" to "deniz@yummyum.com", "sellerId" to "seller_11", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Akdeniz Salatası", "price" to "90 ₺", "description" to "Beyaz peynirli, zeytinyağlı taze salata.", "imageUrl" to "https://images.unsplash.com/photo-1512621776951-a57141f2eefd", "sellerEmail" to "bora@yummyum.com", "sellerId" to "seller_12", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Kuymak / Mıhlama", "price" to "125 ₺", "description" to "Trabzon tel peynirli sıcak kuymak.", "imageUrl" to "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38", "sellerEmail" to "meryem@yummyum.com", "sellerId" to "seller_13", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Fıstıklı Ev Baklavası", "price" to "250 ₺", "description" to "Gaziantep usulü bol boz fıstıklı baklava.", "imageUrl" to "https://images.unsplash.com/photo-1519671482749-fd09be7ccebf", "sellerEmail" to "kemal@yummyum.com", "sellerId" to "seller_14", "timestamp" to System.currentTimeMillis()),
                mapOf("title" to "Ev Yapımı Tarhana (1kg)", "price" to "100 ₺", "description" to "Geleneksel kurutulmuş anne tarhanası.", "imageUrl" to "https://images.unsplash.com/photo-1547592166-23ac45744acd", "sellerEmail" to "sibel@yummyum.com", "sellerId" to "seller_15", "timestamp" to System.currentTimeMillis())
            )
            mockMarket.forEach { db.collection("market").add(it) }
        }
    }

    db.collection("posts").limit(1).get().addOnSuccessListener { snap ->
        if (snap.isEmpty) {
            val mockPosts = listOf(
                mapOf("user" to "zeynep@yummyum.com", "caption" to "Bugün mutfakta harikalar yarattım! Fırında nefis sebzeli tavuk 🍗✨", "imageUrl" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b", "likes" to 42L, "timestamp" to System.currentTimeMillis()),
                mapOf("user" to "cem@yummyum.com", "caption" to "Hafta sonu kahvaltımızın yıldızı ev yapımı krep oldu 🥞🍯", "imageUrl" to "https://images.unsplash.com/photo-1533089860892-a7c6f0a88666", "likes" to 28L, "timestamp" to System.currentTimeMillis()),
                mapOf("user" to "elif@yummyum.com", "caption" to "Akşam yemeği için sıcak bir mercimek çorbası gibisi yok 🍲", "imageUrl" to "https://images.unsplash.com/photo-1547592166-23ac45744acd", "likes" to 35L, "timestamp" to System.currentTimeMillis())
            )
            mockPosts.forEach { db.collection("posts").add(it) }
        }
    }

    if (userId.isNotEmpty()) {
        db.collection("users").document(userId).collection("pantry").limit(1).get().addOnSuccessListener { snap ->
            if (snap.isEmpty) {
                val mockPantry = listOf(
                    mapOf("name" to "Yumurta", "quantity" to "10 Adet", "imageUrl" to "https://images.unsplash.com/photo-1516448702981-d419363a032d"),
                    mapOf("name" to "Domates", "quantity" to "5 Adet", "imageUrl" to "https://images.unsplash.com/photo-1592924357228-91a4daadcfea"),
                    mapOf("name" to "Makarna", "quantity" to "2 Paket", "imageUrl" to "https://images.unsplash.com/photo-1551183053-bf91a1d81141"),
                    mapOf("name" to "Tavuk Göğsü", "quantity" to "500g", "imageUrl" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b"),
                    mapOf("name" to "Dana Kıyma", "quantity" to "400g", "imageUrl" to "https://images.unsplash.com/photo-1607305387299-a3d9611cd469"),
                    mapOf("name" to "Yoğurt", "quantity" to "1 Kase", "imageUrl" to "https://images.unsplash.com/photo-1488477181946-6428a0291777"),
                    mapOf("name" to "Un", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1509440159596-0249088772ff"),
                    mapOf("name" to "Beyaz Peynir", "quantity" to "250g", "imageUrl" to "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d"),
                    mapOf("name" to "Kuru Soğan", "quantity" to "4 Adet", "imageUrl" to "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb"),
                    mapOf("name" to "Patates", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1518977676601-b53f82aba655"),
                    mapOf("name" to "Sivri Biber", "quantity" to "6 Adet", "imageUrl" to "https://images.unsplash.com/photo-1563565375-f3fdfdbefa83"),
                    mapOf("name" to "Tereyağı", "quantity" to "200g", "imageUrl" to "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d"),
                    mapOf("name" to "Zeytinyağı", "quantity" to "1 Şişe", "imageUrl" to "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5"),
                    mapOf("name" to "Kırmızı Mercimek", "quantity" to "1 Paket", "imageUrl" to "https://images.unsplash.com/photo-1547592166-23ac45744acd"),
                    mapOf("name" to "Pirinç", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1586201375761-83865001e31c"),
                    mapOf("name" to "Salça", "quantity" to "1 Kavanoz", "imageUrl" to "https://images.unsplash.com/photo-1534939561126-855b8675edd7"),
                    mapOf("name" to "Taze Maydanoz", "quantity" to "1 Demet", "imageUrl" to "https://images.unsplash.com/photo-1588879460618-924a0b27b3b6"),
                    mapOf("name" to "Salatalık", "quantity" to "4 Adet", "imageUrl" to "https://images.unsplash.com/photo-1449300079323-02e209d9d3a6"),
                    mapOf("name" to "Limon", "quantity" to "3 Adet", "imageUrl" to "https://images.unsplash.com/photo-1534531148831-77b3117462fa"),
                    mapOf("name" to "Süt", "quantity" to "1 Litre", "imageUrl" to "https://images.unsplash.com/photo-1550583724-b2692b85b150")
                )
                mockPantry.forEach { db.collection("users").document(userId).collection("pantry").add(it) }
            }
        }
    }
}

@Composable
fun RootScreen() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var userRole by remember { mutableStateOf("user") }
    var isAdminPanel by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            val db = FirebaseFirestore.getInstance()
            populateMockDataIfNeeded(db, currentUser!!.uid)
            db.collection("users").document(currentUser!!.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        userRole = doc.getString("role") ?: "user"
                    } else {
                        val role = if (currentUser!!.email == "admin@yummyum.com") "admin" else "user"
                        val data = mapOf(
                            "email" to (currentUser!!.email ?: ""),
                            "role" to role,
                            "createdAt" to System.currentTimeMillis()
                        )
                        db.collection("users").document(currentUser!!.uid).set(data)
                        userRole = role
                    }
                }
        }
    }

    if (currentUser == null) {
        AuthScreen(onSuccess = { currentUser = auth.currentUser })
    } else {
        if (isAdminPanel && userRole == "admin") {
            AdminPanelScreen(
                onBackToApp = { isAdminPanel = false },
                onLogout = {
                    auth.signOut()
                    currentUser = null
                    isAdminPanel = false
                }
            )
        } else {
            MainAppScreen(
                userRole = userRole,
                onOpenAdmin = { isAdminPanel = true },
                onLogout = {
                    auth.signOut()
                    currentUser = null
                }
            )
        }
    }
}

@Composable
fun AuthScreen(onSuccess: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Yummyum",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Akıllı Yemek, Alışveriş ve Sosyal Mutfak",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-posta Adresi") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Şifre (En az 6 karakter)") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        message = "Lütfen tüm alanları doldurun."
                        return@Button
                    }
                    isLoading = true
                    message = ""
                    val task = if (isRegister) {
                        auth.createUserWithEmailAndPassword(email.trim(), password)
                    } else {
                        auth.signInWithEmailAndPassword(email.trim(), password)
                    }
                    task.addOnSuccessListener {
                        isLoading = false
                        onSuccess()
                    }.addOnFailureListener {
                        isLoading = false
                        message = it.localizedMessage ?: "Kimlik doğrulama hatası"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(if (isRegister) "Kayıt Ol" else "Giriş Yap", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = {
                isRegister = !isRegister
                message = ""
            }) {
                Text(
                    if (isRegister) "Zaten hesabın var mı? Giriş Yap" else "Hesabın yok mu? Hemen Kayıt Ol",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = {
                email = "admin@yummyum.com"
                password = "123456"
            }) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("👑 Hızlı Admin Hesabı Bilgilerini Doldur", style = MaterialTheme.typography.labelMedium)
            }

            if (message.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

data class TabItem(val title: String, val icon: ImageVector, val index: Int)

object CartManager {
    val items = mutableStateOf<List<Map<String, Any>>>(emptyList())
    fun addItem(item: Map<String, Any>) {
        items.value = items.value + item
    }
    fun removeItem(index: Int) {
        val list = items.value.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            items.value = list
        }
    }
    fun clear() {
        items.value = emptyList()
    }
}

@Composable
fun MainAppScreen(
    userRole: String,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem("Dolap", Icons.Default.Kitchen, 0),
        TabItem("Tarifler", Icons.AutoMirrored.Filled.MenuBook, 1),
        TabItem("Pazar", Icons.Default.Store, 2),
        TabItem("Sepet", Icons.Default.ShoppingCart, 3),
        TabItem("Sosyal", Icons.Default.People, 4),
        TabItem("Profil", Icons.Default.Person, 5)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 10.dp
            ) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.index,
                        onClick = { selectedTab = tab.index },
                        icon = {
                            if (tab.index == 3 && CartManager.items.value.isNotEmpty()) {
                                BadgedBox(badge = { Badge { Text("${CartManager.items.value.size}") } }) {
                                    Icon(tab.icon, contentDescription = tab.title)
                                }
                            } else {
                                Icon(tab.icon, contentDescription = tab.title)
                            }
                        },
                        label = { Text(tab.title, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> PantryScreen()
                1 -> RecipeMatchingScreen()
                2 -> MarketplaceScreen()
                3 -> CartCheckoutScreen(onOrderPlaced = { selectedTab = 5 })
                4 -> SocialFeedScreen()
                5 -> ProfileScreen(userRole = userRole, onOpenAdmin = onOpenAdmin, onLogout = onLogout)
            }
        }
    }
}

// ================= 1. PANTRY SCREEN (WITH PHOTO) =================
@Composable
fun PantryScreen() {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var pantryList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var itemName by remember { mutableStateOf("") }
    var itemQty by remember { mutableStateOf("1 Adet") }
    var itemImageUrl by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).collection("pantry")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        pantryList = snapshot.documents.map { doc ->
                            mapOf(
                                "id" to doc.id,
                                "name" to (doc.getString("name") ?: ""),
                                "quantity" to (doc.getString("quantity") ?: "1"),
                                "imageUrl" to (doc.getString("imageUrl") ?: "")
                            )
                        }.distinctBy { cleanIngredientName(it["name"] ?: "") }
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Buzdolabım", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Evdeki malzemeleri fotoğrafıyla ekle, tarifleri keşfet!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Yeni Malzeme Ekle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Malzeme Adı") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = itemQty,
                        onValueChange = { itemQty = it },
                        label = { Text("Miktar") },
                        modifier = Modifier.width(90.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = itemImageUrl,
                    onValueChange = { itemImageUrl = it },
                    label = { Text("Fotoğraf URL (İsteğe bağlı)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                if (itemImageUrl.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = itemImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (itemName.isNotBlank() && userId.isNotEmpty()) {
                            val data = mapOf(
                                "name" to itemName.trim(),
                                "quantity" to itemQty.trim(),
                                "imageUrl" to itemImageUrl.trim(),
                                "timestamp" to System.currentTimeMillis()
                            )
                            db.collection("users").document(userId).collection("pantry").add(data)
                            itemName = ""
                            itemQty = "1 Adet"
                            itemImageUrl = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Dolaba Ekle", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        if (userId.isNotEmpty()) {
                            db.collection("users").document(userId).collection("pantry").get()
                                .addOnSuccessListener { snap ->
                                    snap.documents.forEach { doc -> doc.reference.delete() }
                                    val samplePantry = listOf(
                                        mapOf("name" to "Yumurta", "quantity" to "10 Adet", "imageUrl" to "https://images.unsplash.com/photo-1516448702981-d419363a032d"),
                                        mapOf("name" to "Domates", "quantity" to "5 Adet", "imageUrl" to "https://images.unsplash.com/photo-1592924357228-91a4daadcfea"),
                                        mapOf("name" to "Makarna", "quantity" to "2 Paket", "imageUrl" to "https://images.unsplash.com/photo-1551183053-bf91a1d81141"),
                                        mapOf("name" to "Tavuk Göğsü", "quantity" to "500g", "imageUrl" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b"),
                                        mapOf("name" to "Dana Kıyma", "quantity" to "400g", "imageUrl" to "https://images.unsplash.com/photo-1607305387299-a3d9611cd469"),
                                        mapOf("name" to "Yoğurt", "quantity" to "1 Kase", "imageUrl" to "https://images.unsplash.com/photo-1488477181946-6428a0291777"),
                                        mapOf("name" to "Un", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1509440159596-0249088772ff"),
                                        mapOf("name" to "Beyaz Peynir", "quantity" to "250g", "imageUrl" to "https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d"),
                                        mapOf("name" to "Kuru Soğan", "quantity" to "4 Adet", "imageUrl" to "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb"),
                                        mapOf("name" to "Patates", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1518977676601-b53f82aba655"),
                                        mapOf("name" to "Sivri Biber", "quantity" to "6 Adet", "imageUrl" to "https://images.unsplash.com/photo-1563565375-f3fdfdbefa83"),
                                        mapOf("name" to "Tereyağı", "quantity" to "200g", "imageUrl" to "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d"),
                                        mapOf("name" to "Zeytinyağı", "quantity" to "1 Şişe", "imageUrl" to "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5"),
                                        mapOf("name" to "Kırmızı Mercimek", "quantity" to "1 Paket", "imageUrl" to "https://images.unsplash.com/photo-1547592166-23ac45744acd"),
                                        mapOf("name" to "Pirinç", "quantity" to "1 kg", "imageUrl" to "https://images.unsplash.com/photo-1586201375761-83865001e31c"),
                                        mapOf("name" to "Salça", "quantity" to "1 Kavanoz", "imageUrl" to "https://images.unsplash.com/photo-1534939561126-855b8675edd7"),
                                        mapOf("name" to "Taze Maydanoz", "quantity" to "1 Demet", "imageUrl" to "https://images.unsplash.com/photo-1588879460618-924a0b27b3b6"),
                                        mapOf("name" to "Salatalık", "quantity" to "4 Adet", "imageUrl" to "https://images.unsplash.com/photo-1449300079323-02e209d9d3a6"),
                                        mapOf("name" to "Limon", "quantity" to "3 Adet", "imageUrl" to "https://images.unsplash.com/photo-1534531148831-77b3117462fa"),
                                        mapOf("name" to "Süt", "quantity" to "1 Litre", "imageUrl" to "https://images.unsplash.com/photo-1550583724-b2692b85b150")
                                    )
                                    samplePantry.forEach { db.collection("users").document(userId).collection("pantry").add(it) }
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("🌟 Örnek Dolap Malzemeleri Yükle (Hızlı Doldur)")
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Dolaptaki Malzemeler (${pantryList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        if (pantryList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Kitchen, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Text("Dolabınız henüz boş. Yukarıdan malzeme ekleyin!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(pantryList) { item ->
                    val imgUrl = item["imageUrl"] ?: ""
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (imgUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = imgUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(50.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Kitchen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item["name"] ?: "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Miktar: ${item["quantity"]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = {
                                val id = item["id"]
                                if (id != null && userId.isNotEmpty()) {
                                    db.collection("users").document(userId).collection("pantry").document(id).delete()
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================= WEB API HELPER (BACKGROUND AUTO-FETCH) =================
fun fetchRecipesFromWebApi(db: FirebaseFirestore, onComplete: (Int) -> Unit = {}) {
    Thread {
        try {
            val url = java.net.URL("https://www.themealdb.com/api/json/v1/1/search.php?s=")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            if (connection.responseCode == 200) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val json = org.json.JSONObject(response)
                val meals = json.optJSONArray("meals")
                var count = 0
                if (meals != null) {
                    for (i in 0 until meals.length()) {
                        val meal = meals.getJSONObject(i)
                        val title = meal.optString("strMeal", "Lezzetli Yemek")
                        val category = meal.optString("strCategory", "Ana Yemek")
                        val instructions = meal.optString("strInstructions", "Tarif detayları mevcut değil.")
                        val thumbnail = meal.optString("strMealThumb", "")

                        val ingredients = mutableListOf<String>()
                        for (j in 1..20) {
                            val ing = meal.optString("strIngredient$j", "").trim()
                            if (ing.isNotBlank()) {
                                ingredients.add(ing.lowercase())
                            }
                        }

                        val recipeMap = mapOf(
                            "title" to title,
                            "category" to category,
                            "time" to "25 dk",
                            "ingredients" to ingredients,
                            "instructions" to instructions,
                            "imageUrl" to thumbnail,
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.collection("recipes").add(recipeMap)
                        count++
                    }
                }
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onComplete(count)
                }
            } else {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onComplete(0)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                onComplete(0)
            }
        }
    }.start()
}

// ================= PANTRY MATCHING HELPER =================
fun cleanIngredientName(name: String): String {
    val units = listOf("kg", "g", "gr", "gram", "paket", "demet", "baş", "adet", "bağ", "diş", "litre", "lt", "ml", "bardak", "kaşık", "çay", "yemek", "tatlı", "su", "pk", "tane")
    var cleaned = name.lowercase(java.util.Locale.forLanguageTag("tr-TR")).trim()
    units.forEach { unit ->
        cleaned = cleaned.replace(Regex("\\b$unit\\b"), "")
    }
    cleaned = cleaned.replace(Regex("[0-9]+"), "").trim()
    return cleaned.trim()
}

fun matchesPantryItem(ingredient: String, pantryItems: List<String>): Boolean {
    val ingClean = cleanIngredientName(ingredient)
    return pantryItems.any { pantry ->
        val pantryClean = cleanIngredientName(pantry)
        pantryClean.isNotBlank() && ingClean.isNotBlank() && (
            ingClean.contains(pantryClean) || 
            pantryClean.contains(ingClean) ||
            ingClean.split(" ").any { word -> word.length > 2 && pantryClean.contains(word) } ||
            pantryClean.split(" ").any { word -> word.length > 2 && ingClean.contains(word) }
        )
    }
}

// ================= 2. RECIPE MATCHING SCREEN (FOODPANDA STYLE) =================
@Composable
fun RecipeMatchingScreen() {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var pantryItems by remember { mutableStateOf<List<String>>(emptyList()) }
    var recipes by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var selectedRecipe by remember { mutableStateOf<Map<String, Any>?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            db.collection("users").document(userId).collection("pantry")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        pantryItems = snapshot.documents.map { (it.getString("name") ?: "").lowercase().trim() }
                    }
                }
        }
    }

    LaunchedEffect(Unit) {
        db.collection("recipes").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                if (snapshot.isEmpty) {
                    fetchRecipesFromWebApi(db) { count ->
                        // Background fetch completed
                    }
                } else {
                    recipes = snapshot.documents.map { doc ->
                        val rawIngredients = doc.get("ingredients") as? List<*>
                        val ingredientList = rawIngredients?.map { it.toString() } ?: emptyList()
                        mapOf(
                            "id" to doc.id,
                            "title" to (doc.getString("title") ?: "İsimsiz Yemek"),
                            "category" to (doc.getString("category") ?: "Ana Yemek"),
                            "time" to (doc.getString("time") ?: "25-35 dk"),
                            "ingredients" to ingredientList,
                            "instructions" to (doc.getString("instructions") ?: "Tarif açıklaması yok."),
                            "imageUrl" to (doc.getString("imageUrl") ?: "")
                        )
                    }
                }
            }
        }
    }

    val categories = listOf("Tümü", "Ana Yemek", "Kahvaltı", "Çorba", "Tatlı", "Dessert", "Side", "Chicken", "Vegetarian")
    var onlyPantryMatch by remember { mutableStateOf(false) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val filteredRecipes = recipes.filter { recipe ->
        val title = (recipe["title"] as? String)?.lowercase() ?: ""
        val category = (recipe["category"] as? String) ?: ""
        val matchesSearch = title.contains(searchQuery.lowercase())
        val matchesCategory = selectedCategory == "Tümü" || category.equals(selectedCategory, ignoreCase = true)
        
        val rawIng = recipe["ingredients"] as? List<*>
        val ingredients = rawIng?.map { it.toString() } ?: emptyList()
        val matchingCount = ingredients.count { ing -> matchesPantryItem(ing, pantryItems) }
        val matchesPantry = !onlyPantryMatch || matchingCount > 0

        matchesSearch && matchesCategory && matchesPantry
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Foodpanda Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { /* Menu action */ }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Menu, contentDescription = "Menü", tint = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "Ev • Akıllı Mutfak Adresi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { /* Favorites */ }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = "Favoriler", tint = MaterialTheme.colorScheme.onSurface)
                }
                Box {
                    IconButton(onClick = { /* Cart */ }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Sepet", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    if (CartManager.items.value.isNotEmpty()) {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Text("${CartManager.items.value.size}")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Foodpanda Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search for recipes & ingredients...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(Modifier.height(14.dp))

        // Foodpanda Quick Service / Category Icon Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val quickItems = listOf("Offers", "Meal for one", "Pantry", "Pick-up", "Pro")
            val icons = listOf(Icons.Default.LocalOffer, Icons.Default.Restaurant, Icons.Default.Kitchen, Icons.Default.Store, Icons.Default.Star)
            quickItems.forEachIndexed { index, title ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { selectedCategory = if (index == 0) "Tümü" else selectedCategory }
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icons[index], contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Foodpanda Filter & Sort Chips Row
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = { showFilterDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (onlyPantryMatch) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    )
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (onlyPantryMatch) MaterialTheme.colorScheme.primary else LocalContentColor.current)
                    Spacer(Modifier.width(4.dp))
                    Text(if (onlyPantryMatch) "Filter (Aktif)" else "Filter", fontSize = 12.sp, fontWeight = if (onlyPantryMatch) FontWeight.Bold else FontWeight.Normal)
                }
            }
            item {
                OutlinedButton(
                    onClick = { /* Sort */ },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Sort ▾", fontSize = 12.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = { /* Cuisines */ },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Cuisines ▾", fontSize = 12.sp)
                }
            }
            item {
                Button(
                    onClick = { /* pandapro */ },
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))
                ) {
                    Text("pandapro", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Section Header "Order again"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Order again (${filteredRecipes.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = {}, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Spacer(Modifier.height(8.dp))

        if (showFilterDialog) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { showFilterDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Text("Tarif Filtreleme", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onlyPantryMatch = !onlyPantryMatch }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("🍳 Dolabımdakilere Göre Filtrele", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Checkbox(
                                checked = onlyPantryMatch,
                                onCheckedChange = { onlyPantryMatch = it }
                            )
                        }
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = { showFilterDialog = false },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Uygula", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (selectedRecipe != null) {
            // Recipe Detail View (Foodpanda Detail Style)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    val detailImg = selectedRecipe!!["imageUrl"] as? String ?: ""
                    if (detailImg.isNotBlank()) {
                        AsyncImage(
                            model = detailImg,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedRecipe!!["title"] as String,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { selectedRecipe = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Kapat")
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("4.9 (3000+) • Süre: ${selectedRecipe!!["time"]}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(20.dp))
                    Text("Gerekli Malzemeler", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    val rawIng = selectedRecipe!!["ingredients"] as? List<*>
                    val ingList = rawIng?.map { it.toString() } ?: emptyList()
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = ingList.joinToString(" • "),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    Text("Hazırlanışı", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selectedRecipe!!["instructions"] as String,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 26.sp
                    )
                }
            }
        } else {
            // Foodpanda Style Restaurant/Dish Cards Grid/List
            if (filteredRecipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Lezzetli tarifler yükleniyor...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredRecipes) { recipe ->
                        val rawIng = recipe["ingredients"] as? List<*>
                        val ingredients = rawIng?.map { it.toString() } ?: emptyList()
                        val matchingCount = ingredients.count { ing -> matchesPantryItem(ing, pantryItems) }
                        val matchPercentage = if (ingredients.isNotEmpty()) (matchingCount * 100) / ingredients.size else 0
                        val imgUrl = recipe["imageUrl"] as? String ?: ""

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRecipe = recipe },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                if (imgUrl.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                    ) {
                                        AsyncImage(
                                            model = imgUrl,
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )

                                        // Foodpanda style PRO / Discount Badge over image
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Surface(
                                                color = Color(0xFF673AB7),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "PRO 20% off",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Surface(
                                                color = Color(0xFF3F51B5),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = "S$0 delivery, min. S$15",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        // Match percentage badge on top right
                                        Surface(
                                            color = if (matchPercentage > 70) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(bottomStart = 16.dp),
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Text(
                                                text = if (matchPercentage > 0) "%$matchPercentage Uyum" else "Öneri",
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = recipe["title"] as String,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text("4.9 (3k+)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${recipe["category"]} • Ev Yemekleri",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.width(4.dp))
                                            Text(recipe["time"] as String, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.width(4.dp))
                                            Text("S$1.99", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// ================= 3. MARKETPLACE SCREEN =================
@Composable
fun MarketplaceScreen() {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var marketItems by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUrl = uri.toString()
        }
    }

    LaunchedEffect(Unit) {
        db.collection("market").orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    if (snapshot.isEmpty) {
                        populateMockDataIfNeeded(db, userId)
                    } else {
                        marketItems = snapshot.documents.map { doc ->
                            mapOf(
                                "id" to doc.id,
                                "title" to (doc.getString("title") ?: ""),
                                "price" to (doc.getString("price") ?: "0 ₺"),
                                "description" to (doc.getString("description") ?: ""),
                                "imageUrl" to (doc.getString("imageUrl") ?: ""),
                                "seller" to (doc.getString("sellerEmail") ?: "Bilinmiyor"),
                                "sellerId" to (doc.getString("sellerId") ?: "")
                            )
                        }
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Yemek & Malzeme Pazarı", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Ev yapımı lezzetleri keşfet veya satış yap", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("İlan")
            }
        }

        Spacer(Modifier.height(16.dp))

        if (marketItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Pazarda henüz ilan bulunmuyor.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(marketItems) { item ->
                    val imgUrl = item["imageUrl"] as? String ?: ""
                    val sellerId = item["sellerId"] as? String ?: ""
                    val itemId = item["id"] as? String ?: ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (imgUrl.isNotBlank()) {
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item["title"] as String, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Text(item["price"] as String, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(item["description"] as String, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Satıcı: ${item["seller"]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        if (itemId.isNotBlank()) {
                                            db.collection("market").document(itemId).delete()
                                        }
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "İlanı Sil", tint = MaterialTheme.colorScheme.error)
                                    }
                                    Spacer(Modifier.width(4.dp))

                                    Button(
                                        onClick = {
                                            CartManager.addItem(item)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Sepet", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Yeni İlan / Lezzet Yayınla",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Yemek / Malzeme Adı") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Fiyat (Örn: 150 ₺)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Açıklama / Detay") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(14.dp))

                    Text("Galeriden Fotoğraf Seç", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))

                    val marketPresets = listOf(
                        "Mantı" to "https://images.unsplash.com/photo-1621996346565-e3d5d6281297",
                        "Sarma" to "https://images.unsplash.com/photo-1541544741938-0af808871cc0",
                        "Yumurta" to "https://images.unsplash.com/photo-1516448702981-d419363a032d",
                        "Tavuk" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b",
                        "Çorba" to "https://images.unsplash.com/photo-1547592166-23ac45744acd"
                    )

                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(marketPresets.size) { index ->
                            val (name, url) = marketPresets[index]
                            val isSelected = imageUrl == url
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { imageUrl = url }
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = name,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(name, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Dosyalardan / Galeriden Seç")
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Veya Fotoğraf URL Girin") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    if (imageUrl.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("İptal")
                        }
                        Button(
                            onClick = {
                                if (title.isNotBlank() && price.isNotBlank()) {
                                    val itemData = mapOf(
                                        "title" to title.trim(),
                                        "price" to price.trim(),
                                        "description" to description.trim(),
                                        "imageUrl" to imageUrl.trim(),
                                        "sellerId" to userId,
                                        "sellerEmail" to (auth.currentUser?.email ?: ""),
                                        "timestamp" to System.currentTimeMillis()
                                    )
                                    db.collection("market").add(itemData)
                                    showAddDialog = false
                                    title = ""
                                    price = ""
                                    description = ""
                                    imageUrl = ""
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Yayınla", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ================= 4. SHOPPING CART & CHECKOUT =================
@Composable
fun CartCheckoutScreen(onOrderPlaced: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var successMsg by remember { mutableStateOf(false) }

    val cartItems = CartManager.items.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Alışveriş Sepeti & Ödeme", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Seçtiğiniz lezzetleri hemen sipariş edin", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(16.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Text("Sepetiniz boş. Mağazadan ürün ekleyin.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sepetteki Ürünler (${cartItems.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    cartItems.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item["title"] as? String ?: "", fontWeight = FontWeight.SemiBold)
                                Text(item["price"] as? String ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { CartManager.removeItem(index) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Kaldır", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Teslimat Bilgileri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Teslimat Adresi") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Telefon Numarası") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Sipariş Notu (Örn: Zili çalmayın)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (address.isNotBlank() && phone.isNotBlank() && cartItems.isNotEmpty() && userId.isNotEmpty()) {
                        cartItems.forEach { item ->
                            val orderData = mapOf(
                                "buyerId" to userId,
                                "itemTitle" to (item["title"] ?: ""),
                                "price" to (item["price"] ?: ""),
                                "seller" to (item["seller"] ?: ""),
                                "address" to address.trim(),
                                "phone" to phone.trim(),
                                "note" to note.trim(),
                                "status" to "Sipariş Alındı",
                                "timestamp" to System.currentTimeMillis()
                            )
                            db.collection("orders").add(orderData)
                        }
                        CartManager.clear()
                        successMsg = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Siparişi Tamamla & Öde", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (successMsg) {
            Spacer(Modifier.height(16.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Siparişiniz başarıyla alındı! 🎉", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { onOrderPlaced() }) {
                        Text("Profil / Siparişlerimi Görüntüle")
                    }
                }
            }
        }
    }
}

// ================= 5. SOCIAL MEDIA / COMMUNITY FEED SCREEN =================
@Composable
fun SocialFeedScreen() {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userEmail = auth.currentUser?.email ?: "Kullanıcı"

    var posts by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var showPostDialog by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.collection("posts").orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    posts = snapshot.documents.map { doc ->
                        mapOf(
                            "id" to doc.id,
                            "user" to (doc.getString("user") ?: "Kullanıcı"),
                            "caption" to (doc.getString("caption") ?: ""),
                            "imageUrl" to (doc.getString("imageUrl") ?: ""),
                            "likes" to (doc.getLong("likes") ?: 0L)
                        )
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Sosyal Mutfak", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Yemekleri paylaş, etkileşime geç", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { showPostDialog = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Paylaş")
            }
        }

        Spacer(Modifier.height(16.dp))

        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Henüz hiç gönderi paylaşılmamış. İlk gönderiyi sen paylaş!", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(posts) { post ->
                    val imgUrl = post["imageUrl"] as? String ?: ""
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text((post["user"] as String).take(1).uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(post["user"] as String, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(post["caption"] as String, style = MaterialTheme.typography.bodyMedium)
                            if (imgUrl.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        val currentLikes = post["likes"] as Long
                                        db.collection("posts").document(post["id"] as String).update("likes", currentLikes + 1)
                                    }) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Beğen", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("${post["likes"]} Beğeni", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPostDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showPostDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Sosyal Mutfakta Paylaş",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Açıklama (Ne pişirdin?)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(14.dp))

                    Text("Galeriden Fotoğraf Seç", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))

                    val galleryPresets = listOf(
                        "Fırında Tavuk" to "https://images.unsplash.com/photo-1598515214211-89d3c73ae83b",
                        "Kahvaltı" to "https://images.unsplash.com/photo-1533089860892-a7c6f0a88666",
                        "Çorba" to "https://images.unsplash.com/photo-1547592166-23ac45744acd",
                        "Mantı" to "https://images.unsplash.com/photo-1621996346565-e3d5d6281297",
                        "Sarma" to "https://images.unsplash.com/photo-1541544741938-0af808871cc0"
                    )

                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(galleryPresets.size) { index ->
                            val (name, url) = galleryPresets[index]
                            val isSelected = imageUrl == url
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable { imageUrl = url }
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = name,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(name, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Veya Fotoğraf URL Girin") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    if (imageUrl.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPostDialog = false },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("İptal")
                        }
                        Button(
                            onClick = {
                                if (caption.isNotBlank()) {
                                    val postData = mapOf(
                                        "user" to userEmail,
                                        "caption" to caption.trim(),
                                        "imageUrl" to imageUrl.trim(),
                                        "likes" to 0L,
                                        "timestamp" to System.currentTimeMillis()
                                    )
                                    db.collection("posts").add(postData)
                                    showPostDialog = false
                                    caption = ""
                                    imageUrl = ""
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Paylaş", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ================= 6. PROFILE & SETTINGS SCREEN =================
@Composable
fun ProfileScreen(
    userRole: String,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val db = FirebaseFirestore.getInstance()
    var orderCount by remember { mutableIntStateOf(0) }

    var fullName by remember { mutableStateOf(user?.displayName ?: "") }
    var newEmail by remember { mutableStateOf(user?.email ?: "") }
    var message by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(user?.uid) {
        if (user?.uid != null) {
            db.collection("orders").whereEqualTo("buyerId", user.uid).get()
                .addOnSuccessListener { orderCount = it.size() }

            db.collection("users").document(user.uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists() && doc.contains("fullName")) {
                        fullName = doc.getString("fullName") ?: ""
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(50.dp), tint = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(12.dp))

        Text(user?.email ?: "Kullanıcı", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Surface(
            color = if (userRole == "admin") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "Rol: ${userRole.uppercase()}",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Toplam Siparişleriniz: $orderCount", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(Modifier.height(24.dp))

        // Account Settings & Profile Management Section
        Text("Hesap ve Profil Ayarları", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Ad Soyad") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                if (user != null && fullName.isNotBlank()) {
                    val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName.trim())
                        .build()
                    user.updateProfile(profileUpdates).addOnSuccessListener {
                        db.collection("users").document(user.uid).update("fullName", fullName.trim())
                        message = "Ad soyad başarıyla güncellendi!"
                        isSuccess = true
                    }.addOnFailureListener {
                        message = it.localizedMessage ?: "Güncelleme hatası"
                        isSuccess = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Ad Soyadı Kaydet", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = newEmail,
            onValueChange = { newEmail = it },
            label = { Text("E-posta Adresi") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                if (user != null && newEmail.isNotBlank()) {
                    user.verifyBeforeUpdateEmail(newEmail.trim()).addOnSuccessListener {
                        message = "E-posta değişikliği için doğrulama bağlantısı yeni adresinize gönderildi! Lütfen onaylayın."
                        isSuccess = true
                    }.addOnFailureListener {
                        message = it.localizedMessage ?: "E-posta güncelleme hatası"
                        isSuccess = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("E-postayı Güncelle (Doğrulama Gönder)", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                if (user?.email != null) {
                    auth.sendPasswordResetEmail(user.email!!).addOnSuccessListener {
                        message = "Şifre sıfırlama e-postası adresinize gönderildi! Lütfen gelen kutunuzu kontrol edin."
                        isSuccess = true
                    }.addOnFailureListener {
                        message = it.localizedMessage ?: "Şifre sıfırlama hatası"
                        isSuccess = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.LockReset, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("E-posta ile Şifre Sıfırla / Değiştir", fontWeight = FontWeight.Bold)
        }

        if (message.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Surface(
                color = if (isSuccess) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = message,
                    color = if (isSuccess) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        if (userRole == "admin") {
            Button(
                onClick = onOpenAdmin,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Root / Yönetici Paneli Aç", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Çıkış Yap", fontWeight = FontWeight.Bold)
        }
    }
}

// ================= ROOT / ADMIN PANEL =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onBackToApp: () -> Unit,
    onLogout: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    var usersList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var recipesList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var marketList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var postsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var adminTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        db.collection("users").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                usersList = snapshot.documents.map { doc ->
                    mapOf(
                        "id" to doc.id,
                        "email" to (doc.getString("email") ?: ""),
                        "role" to (doc.getString("role") ?: "user")
                    )
                }
            }
        }
        db.collection("recipes").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                recipesList = snapshot.documents.map { doc ->
                    mapOf(
                        "id" to doc.id,
                        "title" to (doc.getString("title") ?: "")
                    )
                }
            }
        }
        db.collection("market").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                marketList = snapshot.documents.map { doc ->
                    mapOf(
                        "id" to doc.id,
                        "title" to (doc.getString("title") ?: ""),
                        "seller" to (doc.getString("sellerEmail") ?: "")
                    )
                }
            }
        }
        db.collection("posts").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                postsList = snapshot.documents.map { doc ->
                    mapOf(
                        "id" to doc.id,
                        "user" to (doc.getString("user") ?: ""),
                        "caption" to (doc.getString("caption") ?: "")
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Root & Yönetici Paneli", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackToApp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Çıkış")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(selected = adminTab == 0, onClick = { adminTab = 0 }, label = { Text("Kullanıcı") })
                FilterChip(selected = adminTab == 1, onClick = { adminTab = 1 }, label = { Text("Tarif") })
                FilterChip(selected = adminTab == 2, onClick = { adminTab = 2 }, label = { Text("İlan") })
                FilterChip(selected = adminTab == 3, onClick = { adminTab = 3 }, label = { Text("Sosyal") })
            }

            Spacer(Modifier.height(16.dp))

            when (adminTab) {
                0 -> {
                    Text("Kullanıcı Yönetimi (${usersList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn {
                        items(usersList) { u ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u["email"] as String, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Rol: ${u["role"]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(onClick = {
                                        val newRole = if (u["role"] == "admin") "user" else "admin"
                                        db.collection("users").document(u["id"] as String).update("role", newRole)
                                    }) {
                                        Text(if (u["role"] == "admin") "User" else "Admin")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Text("Tarif Yönetimi (${recipesList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn {
                        items(recipesList) { r ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(r["title"] as String, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { db.collection("recipes").document(r["id"] as String).delete() }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Text("Pazar İlanları Yönetimi (${marketList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn {
                        items(marketList) { m ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m["title"] as String, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Satıcı: ${m["seller"]}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { db.collection("market").document(m["id"] as String).delete() }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    Text("Sosyal Gönderiler Yönetimi (${postsList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn {
                        items(postsList) { p ->
                            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p["user"] as String, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(p["caption"] as String, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { db.collection("posts").document(p["id"] as String).delete() }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
