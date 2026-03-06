import { createRoot } from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router'
import App from './App.tsx'
import OAuthSuccess from './auth/OAuthSuccess.tsx'
import RequireAuth from './auth/RequireAuth.tsx'
import './index.css'
import About from './pages/About.tsx'
import Contact from './pages/Contact.tsx'
import Login from './pages/Login.tsx'
import RootLayout from './pages/RootLayout.tsx'
import Signup from './pages/Signup.tsx'
import Profile from './pages/Users/Profile.tsx'
import UserLayout from './pages/Users/UserLayout.tsx'

createRoot(document.getElementById('root')!).render(
  <BrowserRouter>
    <Routes>
      <Route path="/" element={<RootLayout />} >
        <Route index element={<App />} />
        <Route path="login" element={<Login />} />
        <Route path="signup" element={<Signup />} />
        <Route path="about" element={<About />} />
        <Route path="contact" element={<Contact />} />
        <Route path="oauth-success" element={<OAuthSuccess />} />
        <Route element={<RequireAuth />}>
          <Route path="profile" element={<Profile />}/>
          <Route path="dashboard" element={<UserLayout />} />
        </Route>
      </Route>
    </Routes>
  </BrowserRouter>,
)
