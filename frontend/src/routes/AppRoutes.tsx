import { Navigate, Route, Routes } from 'react-router'
import Layout from '../components/Layout.tsx'
import ChannelsPage from '../pages/ChannelsPage.tsx'
import HistoryPage from '../pages/HistoryPage.tsx'
import LoginPage from '../pages/LoginPage.tsx'
import SendDealPage from '../pages/SendDealPage.tsx'
import SetupPage from '../pages/SetupPage.tsx'
import RequireAuth from './RequireAuth.tsx'

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/setup" element={<SetupPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireAuth />}>
        <Route element={<Layout />}>
          <Route path="/send-deal" element={<SendDealPage />} />
          <Route path="/channels" element={<ChannelsPage />} />
          <Route path="/history" element={<HistoryPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/send-deal" replace />} />
    </Routes>
  )
}
