import { StyleSheet } from 'react-native';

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
  status: {
    marginTop: 20,
    color: "white",
    textAlign: "center",
    paddingHorizontal: 20,
  },
});

export default styles;