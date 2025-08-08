import { initializeApp } from "firebase/app";
import { getDatabase } from "firebase/database";  

const firebaseConfig = {
  apiKey: "AIzaSyDdSg_0isMI_RLWtGgwDdwciaSW4ODLOto",
  authDomain: "yoga-app-3bc12.firebaseapp.com",
  databaseURL: "https://yoga-app-3bc12-default-rtdb.asia-southeast1.firebasedatabase.app",  
  projectId: "yoga-app-3bc12",
  storageBucket: "yoga-app-3bc12.appspot.com",
  messagingSenderId: "860596985048",
  appId: "1:860596985048:android:d257e23aa81e7fc36c8bad"
};

const app = initializeApp(firebaseConfig);
export const db = getDatabase(app); 
