package com.example.campusbuy.data;

import android.content.Context;
import android.util.Log;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FirebaseManager {
    private static final String TAG = "FirebaseManager";

    public static FirebaseAuth auth;
    public static FirebaseFirestore firestore;
    public static User currentUser = null;

    public interface ActionCallback {
        void run();
    }

    public interface ErrorCallback {
        void run(String error);
    }

    public interface UserCallback {
        void run(User user);
    }

    public interface ProductCallback {
        void run(Product product);
    }

    public interface ProductsCallback {
        void run(List<Product> products);
    }

    public interface ChatMessagesCallback {
        void run(List<ChatMessage> messages);
    }

    public interface ChatRoomsCallback {
        void run(List<ChatRoom> rooms);
    }

    public interface OrderCallback {
        void run(Order order);
    }

    public interface OrdersCallback {
        void run(List<Order> orders);
    }

    private interface EmailCallback {
        void run(String email);
    }

    public static void initialize(Context context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp autoApp = null;
                try {
                    autoApp = FirebaseApp.initializeApp(context);
                } catch (Exception e) {
                    Log.w(TAG, "Default FirebaseApp initialization failed", e);
                }

                boolean hasCustomConfig = !FirebaseConfig.API_KEY.equals("AIzaSyYourApiKeyHere");
                boolean isMockLoaded = autoApp != null && autoApp.getOptions().getApiKey().contains("Mock");

                if (hasCustomConfig && (autoApp == null || isMockLoaded)) {
                    if (autoApp != null) {
                        autoApp.delete();
                    }
                    FirebaseOptions options = new FirebaseOptions.Builder()
                        .setApiKey(FirebaseConfig.API_KEY)
                        .setApplicationId(FirebaseConfig.APPLICATION_ID)
                        .setProjectId(FirebaseConfig.PROJECT_ID)
                        .build();
                    FirebaseApp.initializeApp(context, options);
                }
            }
            auth = FirebaseAuth.getInstance();
            firestore = FirebaseFirestore.getInstance();

            FirebaseUser firebaseUser = auth.getCurrentUser();
            if (firebaseUser != null) {
                loadUserProfile(firebaseUser.getUid());
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize Firebase", e);
        }
    }

    public static String getCurrentUid() {
        if (auth != null && auth.getCurrentUser() != null) {
            return auth.getCurrentUser().getUid();
        }
        return currentUser != null && !currentUser.getId().isEmpty() ? currentUser.getId() : null;
    }

    private static boolean ensureReady(ErrorCallback onError) {
        if (auth == null) {
            try {
                auth = FirebaseAuth.getInstance();
            } catch (Exception e) {
                Log.e(TAG, "FirebaseAuth instance unavailable", e);
            }
        }
        if (firestore == null) {
            try {
                firestore = FirebaseFirestore.getInstance();
            } catch (Exception e) {
                Log.e(TAG, "FirebaseFirestore instance unavailable", e);
            }
        }
        if (auth == null || firestore == null) {
            if (onError != null) {
                onError.run("Firebase is not initialized. Check google-services.json and restart the app.");
            }
            return false;
        }
        return true;
    }

    private static String formatDatabaseError(Exception e, String fallback) {
        if (e == null) return fallback;
        if (e instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) e).getCode();
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "Database access denied (PERMISSION_DENIED). Please publish the updated Firestore Security Rules in Firebase Console for project campusbuy-1.";
            } else if (code == FirebaseFirestoreException.Code.UNAVAILABLE
                || code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED) {
                return "Cannot connect to the database. Please check your internet connection and try again.";
            } else if (code == FirebaseFirestoreException.Code.NOT_FOUND) {
                return "Firestore database was not found. Make sure Cloud Firestore is created in Firebase Console.";
            } else if (code == FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                return "Database configuration error: " + e.getMessage();
            }
        }
        if (e instanceof FirebaseNetworkException) {
            return "Network error. Please check your internet connection and try again.";
        }
        return e.getMessage() != null ? e.getMessage() : fallback;
    }

    private static int compareAsc(String a, String b) {
        String safeA = a != null ? a : "";
        String safeB = b != null ? b : "";
        return safeA.compareTo(safeB);
    }

    private static int compareDesc(String a, String b) {
        return compareAsc(b, a);
    }

    private static void saveUserLookup(String userId, String uid, String email) {
        if (firestore == null || userId == null || userId.trim().isEmpty() || uid == null || email == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("uid", uid);
        data.put("email", email);
        firestore.collection("user_lookups").document(userId.trim()).set(data)
            .addOnFailureListener(e -> Log.w(TAG, "Unable to write user_lookups entry", e));
    }

    private static void deleteOrphanedUserAndError(FirebaseUser firebaseUser, String errorMsg, ErrorCallback onError) {
        firebaseUser.delete().addOnCompleteListener(deleteTask -> {
            if (!deleteTask.isSuccessful()) {
                Log.w(TAG, "Failed to delete orphaned auth account", deleteTask.getException());
            }
            if (auth != null) {
                auth.signOut();
            }
            currentUser = null;
            onError.run(errorMsg);
        });
    }

    private static void ensureCurrentUser(UserCallback onReady, ErrorCallback onError) {
        if (currentUser != null) {
            onReady.run(currentUser);
            return;
        }
        if (!ensureReady(onError)) return;
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            onError.run("User not authenticated");
            return;
        }
        firestore.collection("users").document(firebaseUser.getUid()).get()
            .addOnSuccessListener(doc -> {
                User user = doc.toObject(User.class);
                if (user != null) {
                    currentUser = user;
                    onReady.run(user);
                } else {
                    onError.run("User profile not found in database. Please log out and log in again.");
                }
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to load user profile")));
    }

    private static void loadUserProfile(String uid) {
        if (!ensureReady(null)) return;
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener(doc -> {
                currentUser = doc.toObject(User.class);
                if (currentUser != null) {
                    updateUserOnlineStatus(true);
                }
            })
            .addOnFailureListener(e -> Log.e(TAG, "Failed to load cached user profile", e));
    }

    public static void updateUserOnlineStatus(boolean isOnline) {
        if (!ensureReady(null) || auth.getCurrentUser() == null || currentUser == null) return;
        String uid = auth.getCurrentUser().getUid();
        String lastOnlineValue = isOnline ? "online" : String.valueOf(System.currentTimeMillis());
        firestore.collection("users").document(uid).update("lastOnline", lastOnlineValue)
            .addOnFailureListener(e -> Log.w(TAG, "Failed to update online status", e));
    }

    public static ListenerRegistration listenToUserPresence(String userId, UserCallback callback) {
        if (!ensureReady(null) || userId == null || userId.isEmpty()) {
            return () -> {};
        }
        return firestore.collection("users").document(userId)
            .addSnapshotListener((snapshot, e) -> {
                if (e != null) {
                    Log.w(TAG, "Presence listener error", e);
                    return;
                }
                if (snapshot != null) {
                    User user = snapshot.toObject(User.class);
                    callback.run(user);
                }
            });
    }

    public static void register(
        String name,
        String enrollmentOrTeacherId,
        String email,
        String password,
        String role,
        String address,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        String cleanName = name.trim();
        String cleanId = enrollmentOrTeacherId.trim();
        String cleanEmail = email.trim();

        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener(authResult -> {
                FirebaseUser firebaseUser = authResult.getUser();
                if (firebaseUser == null) {
                    onError.run("Registration failed: Account creation error");
                    return;
                }
                String uid = firebaseUser.getUid();
                String authEmail = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : cleanEmail;

                // Check if the Enrollment Number / Teacher ID is already registered by another user
                firestore.collection("users")
                    .whereEqualTo("userId", cleanId)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        boolean isDuplicate = false;
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            if (!doc.getId().equals(uid)) {
                                isDuplicate = true;
                                break;
                            }
                        }

                        if (isDuplicate) {
                            String label = role.equals("TEACHER") ? "Teacher ID" : "Enrollment Number";
                            deleteOrphanedUserAndError(firebaseUser, "This " + label + " is already registered.", onError);
                        } else {
                            User newUser = new User(
                                uid,
                                cleanId,
                                authEmail,
                                cleanName,
                                role,
                                address,
                                "online",
                                String.valueOf(System.currentTimeMillis())
                            );
                            firestore.collection("users").document(uid).set(newUser)
                                .addOnSuccessListener(unused -> {
                                    saveUserLookup(cleanId, uid, authEmail);
                                    firebaseUser.sendEmailVerification()
                                        .addOnCompleteListener(task -> {
                                            auth.signOut();
                                            currentUser = null;
                                            if (task.isSuccessful()) {
                                                onSuccess.run();
                                            } else {
                                                onError.run(formatDatabaseError(task.getException(), "Account created, but failed to send verification email. Please use Resend Verification Email."));
                                            }
                                        });
                                })
                                .addOnFailureListener(e -> {
                                    deleteOrphanedUserAndError(
                                        firebaseUser,
                                        formatDatabaseError(e, "Failed to save user profile to database"),
                                        onError
                                    );
                                });
                        }
                    })
                    .addOnFailureListener(e -> {
                        deleteOrphanedUserAndError(
                            firebaseUser,
                            formatDatabaseError(e, "Failed to verify Enrollment Number uniqueness"),
                            onError
                        );
                    });
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Registration failed")));
    }

    private static void resolveEmailByUserId(String userId, EmailCallback onEmail, ErrorCallback onError) {
        firestore.collection("user_lookups").document(userId).get()
            .addOnCompleteListener(lookupTask -> {
                if (lookupTask.isSuccessful() && lookupTask.getResult() != null && lookupTask.getResult().exists()) {
                    String email = lookupTask.getResult().getString("email");
                    if (email != null && !email.isEmpty()) {
                        onEmail.run(email);
                        return;
                    }
                }
                // Fallback for existing accounts created before user_lookups was added
                firestore.collection("users")
                    .whereEqualTo("userId", userId)
                    .get()
                    .addOnSuccessListener(snapshot -> {
                        DocumentSnapshot doc = snapshot.isEmpty() ? null : snapshot.getDocuments().get(0);
                        if (doc != null) {
                            User user = doc.toObject(User.class);
                            String email = user != null ? user.getEmail() : null;
                            if (email != null && !email.isEmpty()) {
                                onEmail.run(email);
                            } else {
                                onError.run("Email address not found in profile");
                            }
                        } else {
                            onError.run("No profile found with the given ID. Try logging in with your registered email address.");
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (e instanceof FirebaseFirestoreException
                            && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            onError.run("Cannot look up ID because Firestore rules block unauthenticated reads. Try logging in with your registered email address, or publish the updated Firestore Security Rules.");
                        } else {
                            onError.run(formatDatabaseError(e, "Login query failed"));
                        }
                    });
            });
    }

    private static void signInWithEmail(
        String email,
        String password,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {
                FirebaseUser firebaseUser = authResult.getUser();
                if (firebaseUser != null && firebaseUser.isEmailVerified()) {
                    String uid = firebaseUser.getUid();
                    firestore.collection("users").document(uid).get()
                        .addOnSuccessListener(doc -> {
                            User user = doc.toObject(User.class);
                            if (user != null) {
                                currentUser = user;
                                String canonicalEmail = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : user.getEmail();
                                saveUserLookup(user.getUserId(), uid, canonicalEmail);
                                updateUserOnlineStatus(true);
                                onSuccess.run();
                            } else {
                                auth.signOut();
                                currentUser = null;
                                onError.run("User profile not found in database. Please register again.");
                            }
                        })
                        .addOnFailureListener(e -> {
                            auth.signOut();
                            currentUser = null;
                            onError.run(formatDatabaseError(e, "Failed to load user profile from database"));
                        });
                } else {
                    auth.signOut();
                    currentUser = null;
                    onError.run("EMAIL_NOT_VERIFIED");
                }
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Login failed: incorrect password")));
    }

    public static void login(
        String userId,
        String password,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        String identifier = userId.trim();
        if (identifier.contains("@")) {
            signInWithEmail(identifier, password, onSuccess, onError);
        } else {
            resolveEmailByUserId(
                identifier,
                email -> signInWithEmail(email, password, onSuccess, onError),
                onError
            );
        }
    }

    private static void sendVerificationForEmail(
        String email,
        String password,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {
                if (authResult.getUser() != null) {
                    authResult.getUser().sendEmailVerification()
                        .addOnSuccessListener(unused -> {
                            auth.signOut();
                            onSuccess.run();
                        })
                        .addOnFailureListener(e -> {
                            auth.signOut();
                            onError.run(formatDatabaseError(e, "Failed to resend verification email"));
                        });
                } else {
                    onError.run("Failed to authenticate user");
                }
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Incorrect password")));
    }

    public static void resendVerificationEmail(
        String userId,
        String password,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        String identifier = userId.trim();
        if (identifier.contains("@")) {
            sendVerificationForEmail(identifier, password, onSuccess, onError);
        } else {
            resolveEmailByUserId(
                identifier,
                email -> sendVerificationForEmail(email, password, onSuccess, onError),
                onError
            );
        }
    }

    public static void logout() {
        updateUserOnlineStatus(false);
        if (auth != null) {
            auth.signOut();
        }
        currentUser = null;
    }

    public static void createProduct(
        String title,
        String description,
        double price,
        String category,
        String condition,
        List<String> imagesList,
        String address,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        ensureCurrentUser(seller -> {
            DocumentReference productRef = firestore.collection("products").document();
            String imageBase64 = (imagesList != null && !imagesList.isEmpty()) ? imagesList.get(0) : null;
            Product product = new Product(
                productRef.getId(),
                title,
                description,
                price,
                category,
                condition,
                imageBase64,
                imagesList,
                seller,
                "AVAILABLE",
                address,
                String.valueOf(System.currentTimeMillis())
            );
            productRef.set(product)
                .addOnSuccessListener(unused -> onSuccess.run())
                .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to list item")));
        }, onError);
    }

    public static void markProductAsSold(String productId, ActionCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        firestore.collection("products").document(productId).update("status", "SOLD")
            .addOnSuccessListener(unused -> onSuccess.run())
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to mark product as sold")));
    }

    public static void getProductById(String productId, ProductCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        firestore.collection("products").document(productId).get()
            .addOnSuccessListener(doc -> onSuccess.run(doc.toObject(Product.class)))
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to load product details")));
    }

    public static void getProducts(
        String category,
        ProductsCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        Query query = firestore.collection("products").whereEqualTo("status", "AVAILABLE");
        if (category != null && !category.equals("All")) {
            query = query.whereEqualTo("category", category);
        }
        query.get()
            .addOnSuccessListener(snapshot -> {
                List<Product> list = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Product prod = doc.toObject(Product.class);
                    if (prod != null) {
                        list.add(prod);
                    }
                }
                list.sort((p1, p2) -> compareDesc(p1.getCreatedAt(), p2.getCreatedAt()));
                onSuccess.run(list);
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to fetch products")));
    }

    public static void deleteProduct(String productId, ActionCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        firestore.collection("products").document(productId).delete()
            .addOnSuccessListener(unused -> onSuccess.run())
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to delete product")));
    }

    public static void sendMessage(
        String receiverId,
        String receiverName,
        String productId,
        String productTitle,
        String content,
        ActionCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        ensureCurrentUser(sender ->
            firestore.collection("users").document(receiverId).get()
                .addOnSuccessListener(receiverDoc -> {
                    User receiver = receiverDoc.toObject(User.class);
                    if (receiver == null) {
                        receiver = new User(receiverId, "", "", receiverName, "", "", "", "");
                    }
                    final User finalReceiver = receiver;
                    firestore.collection("products").document(productId).get()
                        .addOnSuccessListener(productDoc -> {
                            Product product = productDoc.toObject(Product.class);
                            if (product == null) {
                                product = new Product(productId, productTitle, "", 0.0, "", "", null, new ArrayList<>(), new User(), "", "", "");
                            }
                            DocumentReference msgRef = firestore.collection("chat_messages").document();
                            ChatMessage chatMessage = new ChatMessage(
                                msgRef.getId(),
                                sender,
                                finalReceiver,
                                product,
                                content,
                                String.valueOf(System.currentTimeMillis())
                            );
                            msgRef.set(chatMessage)
                                .addOnSuccessListener(unused -> onSuccess.run())
                                .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to send message")));
                        })
                        .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to fetch product reference")));
                })
                .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to fetch receiver reference"))),
            onError
        );
    }

    public static ListenerRegistration listenToChatMessages(
        String productId,
        String otherUserId,
        ChatMessagesCallback callback
    ) {
        if (!ensureReady(null) || auth.getCurrentUser() == null) {
            return () -> {};
        }
        String uid = auth.getCurrentUser().getUid();
        final List<ChatMessage> sentList = new ArrayList<>();
        final List<ChatMessage> receivedList = new ArrayList<>();
        final Object lock = new Object();

        Runnable emitMerged = () -> {
            List<ChatMessage> merged;
            synchronized (lock) {
                Map<String, ChatMessage> byId = new LinkedHashMap<>();
                for (ChatMessage m : sentList) {
                    byId.put(m.getId(), m);
                }
                for (ChatMessage m : receivedList) {
                    byId.put(m.getId(), m);
                }
                merged = new ArrayList<>(byId.values());
            }
            merged.sort((m1, m2) -> compareAsc(m1.getTimestamp(), m2.getTimestamp()));
            callback.run(merged);
        };

        ListenerRegistration sentReg = firestore.collection("chat_messages")
            .whereEqualTo("product.id", productId)
            .whereEqualTo("sender.id", uid)
            .whereEqualTo("receiver.id", otherUserId)
            .addSnapshotListener((snapshot, e) -> {
                if (e != null) {
                    Log.e(TAG, "Chat listener (sent) error", e);
                    return;
                }
                synchronized (lock) {
                    sentList.clear();
                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            ChatMessage msg = doc.toObject(ChatMessage.class);
                            if (msg != null) sentList.add(msg);
                        }
                    }
                }
                emitMerged.run();
            });

        ListenerRegistration receivedReg = firestore.collection("chat_messages")
            .whereEqualTo("product.id", productId)
            .whereEqualTo("sender.id", otherUserId)
            .whereEqualTo("receiver.id", uid)
            .addSnapshotListener((snapshot, e) -> {
                if (e != null) {
                    Log.e(TAG, "Chat listener (received) error", e);
                    return;
                }
                synchronized (lock) {
                    receivedList.clear();
                    if (snapshot != null) {
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            ChatMessage msg = doc.toObject(ChatMessage.class);
                            if (msg != null) receivedList.add(msg);
                        }
                    }
                }
                emitMerged.run();
            });

        return () -> {
            sentReg.remove();
            receivedReg.remove();
        };
    }

    public static void getChatRooms(ChatRoomsCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        String uid = getCurrentUid();
        if (uid == null) {
            onError.run("User not authenticated");
            return;
        }
        Task<QuerySnapshot> sentTask = firestore.collection("chat_messages")
            .whereEqualTo("sender.id", uid)
            .get();
        Task<QuerySnapshot> receivedTask = firestore.collection("chat_messages")
            .whereEqualTo("receiver.id", uid)
            .get();

        Tasks.whenAllSuccess(sentTask, receivedTask)
            .addOnSuccessListener(results -> {
                Map<String, ChatMessage> byId = new LinkedHashMap<>();
                for (Object result : results) {
                    if (result instanceof QuerySnapshot) {
                        for (DocumentSnapshot doc : ((QuerySnapshot) result).getDocuments()) {
                            ChatMessage msg = doc.toObject(ChatMessage.class);
                            if (msg != null) {
                                byId.put(msg.getId(), msg);
                            }
                        }
                    }
                }
                List<ChatMessage> userMessages = new ArrayList<>(byId.values());
                userMessages.sort((m1, m2) -> compareDesc(m1.getTimestamp(), m2.getTimestamp()));

                Map<String, ChatRoom> roomsMap = new LinkedHashMap<>();
                for (ChatMessage msg : userMessages) {
                    User otherUser = msg.getSender().getId().equals(uid) ? msg.getReceiver() : msg.getSender();
                    String key = msg.getProduct().getId() + "_" + otherUser.getId();
                    if (!roomsMap.containsKey(key)) {
                        roomsMap.put(key, new ChatRoom(msg.getProduct(), otherUser, msg));
                    }
                }
                onSuccess.run(new ArrayList<>(roomsMap.values()));
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to fetch conversations")));
    }

    public static void createOrder(
        Product product,
        String paymentMethod,
        OrderCallback onSuccess,
        ErrorCallback onError
    ) {
        if (!ensureReady(onError)) return;
        ensureCurrentUser(buyer -> {
            String orderId = firestore.collection("orders").document().getId();
            Order order = new Order(
                orderId,
                product,
                buyer,
                product.getSeller(),
                product.getPrice(),
                paymentMethod,
                "COMPLETED",
                "DELIVERED",
                "TXN-" + System.currentTimeMillis(),
                String.valueOf(System.currentTimeMillis())
            );

            firestore.runTransaction(transaction -> {
                DocumentReference productRef = firestore.collection("products").document(product.getId());
                transaction.update(productRef, "status", "SOLD");

                DocumentReference orderRef = firestore.collection("orders").document(orderId);
                transaction.set(orderRef, order);
                return null;
            })
            .addOnSuccessListener(unused -> onSuccess.run(order))
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Checkout failed")));
        }, onError);
    }

    public static void getMyPurchases(OrdersCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        String uid = getCurrentUid();
        if (uid == null) {
            onError.run("User not authenticated");
            return;
        }
        firestore.collection("orders")
            .whereEqualTo("buyer.id", uid)
            .get()
            .addOnSuccessListener(snapshot -> {
                List<Order> list = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Order ord = doc.toObject(Order.class);
                    if (ord != null) {
                        list.add(ord);
                    }
                }
                list.sort((o1, o2) -> compareDesc(o1.getCreatedAt(), o2.getCreatedAt()));
                onSuccess.run(list);
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to load purchases")));
    }

    public static void getMySales(OrdersCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        String uid = getCurrentUid();
        if (uid == null) {
            onError.run("User not authenticated");
            return;
        }
        firestore.collection("orders")
            .whereEqualTo("seller.id", uid)
            .get()
            .addOnSuccessListener(snapshot -> {
                List<Order> list = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Order ord = doc.toObject(Order.class);
                    if (ord != null) {
                        list.add(ord);
                    }
                }
                list.sort((o1, o2) -> compareDesc(o1.getCreatedAt(), o2.getCreatedAt()));
                onSuccess.run(list);
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to load sales")));
    }

    public static void getMyListings(ProductsCallback onSuccess, ErrorCallback onError) {
        if (!ensureReady(onError)) return;
        String uid = getCurrentUid();
        if (uid == null) {
            onError.run("User not authenticated");
            return;
        }
        firestore.collection("products")
            .whereEqualTo("seller.id", uid)
            .get()
            .addOnSuccessListener(snapshot -> {
                List<Product> list = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Product prod = doc.toObject(Product.class);
                    if (prod != null) {
                        list.add(prod);
                    }
                }
                list.sort((p1, p2) -> compareDesc(p1.getCreatedAt(), p2.getCreatedAt()));
                onSuccess.run(list);
            })
            .addOnFailureListener(e -> onError.run(formatDatabaseError(e, "Failed to load listings")));
    }
}
