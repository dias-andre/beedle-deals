import { Navigate, Route, Routes } from 'react-router'
import Layout from '../components/Layout.tsx'
import ApiKeysPage from '../pages/ApiKeysPage.tsx'
import ChannelsPage from '../pages/ChannelsPage.tsx'
import GettingStartedPage from '../pages/GettingStartedPage.tsx'
import HistoryPage from '../pages/HistoryPage.tsx'
import IntegrationsPage from '../pages/IntegrationsPage.tsx'
import LoginPage from '../pages/LoginPage.tsx'
import OverviewPage from '../pages/OverviewPage.tsx'
import SendDealPage from '../pages/SendDealPage.tsx'
import SettingsPage from '../pages/SettingsPage.tsx'
import SetupPage from '../pages/SetupPage.tsx'
import UsersPage from '../pages/UsersPage.tsx'
import RequireAuth from './RequireAuth.tsx'

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/setup" element={<SetupPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireAuth />}>
        <Route element={<Layout />}>
          <Route path="/" element={<OverviewPage />} />
          <Route path="/send-deal" element={<SendDealPage />} />
          <Route path="/history" element={<HistoryPage />} />
          <Route path="/channels" element={<ChannelsPage />} />
          <Route path="/getting-started" element={<GettingStartedPage />} />
          <Route path="/integrations" element={<IntegrationsPage />} />
          <Route path="/api-keys" element={<ApiKeysPage />} />
          <Route path="/users" element={<UsersPage />} />
          <Route path="/settings" element={<SettingsPage />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
