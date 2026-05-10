import { useEffect, useState } from "react";
import { NativeModules, Text, TouchableOpacity, View } from "react-native";
import styles from "./styles";

export default function App() {
  const [status, setStatus] = useState("Chargement...");

  useEffect(() => {
    const { PowerModule } = NativeModules;
    if (
      !PowerModule ||
      typeof PowerModule.isAdminActive !== "function" ||
      typeof PowerModule.lockScreen !== "function" ||
      typeof PowerModule.requestAdminPermission !== "function"
    ) {
      setStatus("Module natif non lié");
      return;
    }

    try {
      PowerModule.isAdminActive((error, active) => {
        if (error) {
          setStatus(`Impossible de vérifier l'état admin : ${error}`);
          return;
        }
        setStatus(active ? "Admin activé" : "Admin non activé");
      });
    } catch (error) {
      setStatus(`Erreur JS : ${error?.message || String(error)}`);
    }
  }, []);

  const handleLock = () => {
    const { PowerModule } = NativeModules;
    if (
      !PowerModule ||
      typeof PowerModule.isAdminActive !== "function" ||
      typeof PowerModule.lockScreen !== "function" ||
      typeof PowerModule.requestAdminPermission !== "function"
    ) {
      setStatus("Module natif non lié");
      return;
    }

    setStatus("Vérification admin...");
    try {
      PowerModule.isAdminActive((error, active) => {
        if (error) {
          setStatus(`Erreur admin : ${error}`);
          return;
        }

        if (!active) {
          setStatus("Admin non activé. Demande permission...");
          PowerModule.requestAdminPermission((requestError, requestResult) => {
            if (requestError) {
              setStatus(`Erreur permission : ${requestError}`);
              return;
            }
            setStatus(String(requestResult));
          });
          return;
        }

        setStatus("Admin activé");
        PowerModule.lockScreen((lockError, lockResult) => {
          if (lockError) {
            setStatus(`Erreur verrouillage : ${lockError}`);
            return;
          }
          setStatus(String(lockResult));
        });
      });
    } catch (error) {
      setStatus(`Erreur JS : ${error?.message || String(error)}`);
    }
  };

  return (
    <View style={styles.container}>
      <TouchableOpacity style={styles.button} onPress={handleLock}>
        <Text style={styles.text}>LOCK SCREEN</Text>
      </TouchableOpacity>
      <Text style={styles.status}>{status}</Text>
    </View>
  );
}
