import { View, Text, FlatList, TextInput, StyleSheet, TouchableOpacity, Alert } from "react-native";
import { useEffect, useState } from "react";
import { db } from "../firebaseConfig";
import { ref, onValue, push } from "firebase/database";

export default function Index() {
  const [classes, setClasses] = useState<any[]>([]);
  const [filtered, setFiltered] = useState<any[]>([]);
  const [searchDay, setSearchDay] = useState("");
  const [searchTime, setSearchTime] = useState("");
  const [cart, setCart] = useState<any[]>([]);
  const [email, setEmail] = useState("");
  const [showEmailInput, setShowEmailInput] = useState(false); 

  // Get data from Realtime Database
  const fetchClasses = () => {
    const coursesRef = ref(db, "yoga_courses");
    onValue(coursesRef, (snapshot) => {
      const data = snapshot.val();
      if (data) {
        const list = Object.entries(data).map(([id, value]: [string, any]) => ({
          id,
          ...value,
        }));
        setClasses(list);
        setFiltered(list);
      } else {
        setClasses([]);
        setFiltered([]);
      }
    });
  };

  useEffect(() => {
    fetchClasses();
  }, []);

  useEffect(() => {
    let results = classes;

    if (searchDay) {
      results = results.filter((item) =>
        item.dayofweek.toLowerCase().includes(searchDay.toLowerCase())
      );
    }

    if (searchTime) {
      results = results.filter((item) =>
        item.time.toLowerCase().includes(searchTime.toLowerCase())
      );
    }

    setFiltered(results);
  }, [searchDay, searchTime, classes]);

  // Add class to cart
  const addToCart = (yogaClass: any) => {
    if (!cart.find((c) => c.id === yogaClass.id)) {
      setCart([...cart, yogaClass]);
    }
  };

  // Add to cloud
  const submitBooking = () => {
    if (cart.length === 0) {
      Alert.alert("Your cart is empty");
      return;
    }

    if (!email) {
      setShowEmailInput(true); 
      Alert.alert("Please enter your email before submitting");
      return;
    }

    const bookingsRef = ref(db, "bookings");
    push(bookingsRef, {
      email,
      classes: cart,
      createdAt: new Date().toISOString(),
    });

    Alert.alert("Booking submitted successfully!");
    setCart([]); 
    setEmail("");
    setShowEmailInput(false);
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Seach</Text>

      <TextInput
        placeholder="Search by day (e.g. Monday)"
        value={searchDay}
        onChangeText={setSearchDay}
        style={styles.input}
      />
      <TextInput
        placeholder="Search by time (e.g. 08:00)"
        value={searchTime}
        onChangeText={setSearchTime}
        style={styles.input}
      />

      <FlatList
        data={filtered}
        keyExtractor={(item) => item.id}
        renderItem={({ item }) => (
          <View style={styles.card}>
            <Text style={styles.name}>Type: {item.type}</Text>
            <Text>
              {item.dayofweek} - {item.time}
            </Text>
            <Text>Capacity: {item.capacity}</Text>
            <Text>Price: ${item.price}</Text>
            <Text>{item.description}</Text>

            <TouchableOpacity
              style={styles.cartButton}
              onPress={() => addToCart(item)}
            >
              <Text style={styles.cartButtonText}>Add to Cart</Text>
            </TouchableOpacity>
          </View>
        )}
      />

      <Text style={{ marginTop: 10, fontWeight: "bold" }}>
        Cart: {cart.length} items
      </Text>

      {showEmailInput && (
        <TextInput
          placeholder="Your email"
          value={email}
          onChangeText={setEmail}
          keyboardType="email-address"
          autoCapitalize="none"
          style={styles.input}
        />
      )}

      <TouchableOpacity style={styles.submitButton} onPress={submitBooking}>
        <Text style={styles.submitText}>Submit Booking</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, padding: 20, paddingTop: 50, backgroundColor: "#fff" },
  title: { fontSize: 24, fontWeight: "bold", marginBottom: 10 },
  input: {
    borderWidth: 1,
    borderColor: "#ccc",
    borderRadius: 8,
    padding: 10,
    marginBottom: 10,
  },
  card: {
    padding: 12,
    borderWidth: 1,
    borderColor: "#ddd",
    borderRadius: 10,
    marginBottom: 12,
    backgroundColor: "#f9f9f9",
    position: "relative",
  },
  name: { fontWeight: "bold", fontSize: 18 },
  cartButton: {
    backgroundColor: "#4CAF50",
    paddingVertical: 6,
    paddingHorizontal: 10,
    borderRadius: 6,
    alignSelf: "flex-end",
    marginTop: 6,
  },
  cartButtonText: {
    color: "#fff",
    fontSize: 14,
  },
  submitButton: {
    backgroundColor: "#FF5722",
    paddingVertical: 12,
    borderRadius: 8,
    marginTop: 10,
    alignItems: "center",
  },
  submitText: {
    color: "#fff",
    fontSize: 16,
    fontWeight: "bold",
  },
});
