import React, { useContext, useEffect, useState } from "react";
import {
  BrowserRouter,
  Routes,
  Route,
  useLocation,
  Navigate,
} from "react-router-dom";
import { Box, Button } from "@mui/material";
import { AuthContext } from "react-oauth2-code-pkce";
import { useDispatch } from "react-redux";
import { setCredentials } from "./store/authSlice";
import ActivityForm from "./components/ActivityForm";
import ActivityList from "./components/ActivityList";
import ActivityDetail from "./components/ActivityDetail";

function ActivitiesPage() {
  return (
    <Box component="section" sx={{ p: 2, border: "2px solid grey" }}>
      <ActivityForm onActivitiesAdded={() => window.location.reload()} />
      <ActivityList />
    </Box>
  );
}

function App() {
  const { token, tokenData, logIn, logOut, isAuthenticated } =
    useContext(AuthContext);
  const dispatch = useDispatch();
  const [authReady, setAuthReady] = useState(false);

  useEffect(() => {
    if (token) {
      dispatch(setCredentials({ token, user: tokenData }));
      setAuthReady(true);
    }
  }, [token, tokenData, dispatch]);

  return (
    <BrowserRouter>
      {!token ? (
        <Button variant="contained" color="#dc004e" onClick={() => logIn()}>
          Login
        </Button>
      ) : (
        <Box component="section" sx={{ p: 2, border: "2px solid grey" }}>
          <Routes>
            <Route path="/activities" element={<ActivitiesPage />} />
            <Route path="/activities/:id" element={<ActivityDetail />} />
            {/* <Route path="/login" element={<LoginPage />} /> */}
            <Route
              path="/"
              element={
                token ? <Navigate to="/activities" /> : <Navigate to="/login" />
              }
            />
          </Routes>
        </Box>
      )}

      <Routes>
        <Route></Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
