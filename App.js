import { useEffect, useState } from "react";
import { NativeModules, Text, TouchableOpacity, View } from "react-native";
import styles from "./styles";

export default function App() {
  const [status, setStatus] = useState("Chargement...");
  const [showUI, setShowUI] = useState(true);

  const isPowerModuleReady = () => {
    const { PowerModule } = NativeModules;
    return (
      PowerModule &&
      typeof PowerModule.isAdminActive === "function" &&
      typeof PowerModule.lockScreen === "function" &&
      typeof PowerModule.requestAdminPermission === "function"
    );
  };

  const autoLock = () => {
    if (!isPowerModuleReady()) {
      setStatus("Module natif non lié");
      setShowUI(true);
      return;
    }

    const { PowerModule } = NativeModules;
    try {
      PowerModule.lockScreen((lockError, lockResult) => {
        if (lockError) {
          setStatus(`Erreur verrouillage : ${lockError}`);
          setShowUI(true);
          return;
        }

        setStatus(String(lockResult));
      });
    } catch (error) {
      setStatus(`Erreur JS : ${error?.message || String(error)}`);
      setShowUI(true);
    }
  };

  const requestAdminPermission = () => {
    if (!isPowerModuleReady()) {
      setStatus("Module natif non lié");
      return;
    }

    const { PowerModule } = NativeModules;
    try {
      PowerModule.requestAdminPermission((requestError, requestResult) => {
        if (requestError) {
          setStatus(`Erreur permission : ${requestError}`);
          return;
        }
        setStatus(String(requestResult));
      });
    } catch (error) {
      setStatus(`Erreur JS : ${error?.message || String(error)}`);
    }
  };

  useEffect(() => {
    if (!isPowerModuleReady()) {
      setStatus("Module natif non lié");
      setShowUI(true);
      return;
    }

    const { PowerModule } = NativeModules;
    try {
      PowerModule.isAdminActive((error, active) => {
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
    } catch (error) {
      setStatus(`Erreur JS : ${error?.message || String(error)}`);
      setShowUI(true);
    }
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
