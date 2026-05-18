import { useCallback, useEffect, useState } from "react";
import { NativeModules, Text, TouchableOpacity, View } from "react-native";
import styles from "./styles";

export default function App() {
  const [status, setStatus] = useState("Chargement...");
  const [showUI, setShowUI] = useState(true);

  const autoLock = useCallback(() => {
    const { PowerModule } = NativeModules;
    PowerModule.lockScreen((lockError: string, lockResult: object) => {
      if (lockError) {
        setStatus(`Erreur verrouillage : ${lockError}`);
        setShowUI(true);
        return;
      }

      setStatus(String(lockResult));
    });
  }, []);

  const requestAdminPermission = useCallback(() => {
    const { PowerModule } = NativeModules;
    PowerModule.requestAdminPermission(
      (requestError: string, requestResult: object) => {
        if (requestError) {
          setStatus(`Erreur permission : ${requestError}`);
          return;
        }
        setStatus(String(requestResult));
      },
    );
  }, []);

  useEffect(() => {
    const { PowerModule } = NativeModules;
    PowerModule.isAdminActive((error: string, active: boolean) => {
      if (error) {
        setStatus(`Impossible de vérifier l'état admin : ${error}`);
        setShowUI(true);
        return;
      }

      if (active) {
        setShowUI(false);
        autoLock();
        return;
      }

      setStatus("Admin non activé");
      setShowUI(true);
    });
  }, []);

  if (!showUI) {
    return null;
  }

  return (
    <View style={styles.container}>
      <Text style={styles.text}>{status}</Text>
      <TouchableOpacity style={styles.button} onPress={requestAdminPermission}>
        <Text style={styles.text}>Ouvrir paramètres de sécurité</Text>
      </TouchableOpacity>
    </View>
  );
}
