import React from "react";
import { StyleSheet, Text, TouchableOpacity, View } from "react-native";

// Note: We will link the native 'PowerModule' here in the next step
export default function App() {
  const handleLock = () => {
    console.log("Lock requested!");
    // This is where we call the native module:
    // PowerModule.lockScreen();
  };

  return (
    <View style={styles.container}>
      <TouchableOpacity style={styles.button} onPress={handleLock}>
        <Text style={styles.text}>LOCK SCREEN</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: "#121212",
    justifyContent: "center",
    alignItems: "center",
  },
  button: {
    width: 200,
    height: 200,
    borderRadius: 100,
    backgroundColor: "#ff4444",
    justifyContent: "center",
    alignItems: "center",
    elevation: 10,
  },
  text: { color: "white", fontWeight: "bold", fontSize: 20 },
});
