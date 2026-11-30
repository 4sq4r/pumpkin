import { AUTH_TITLES } from '../../utils/authModes'
import { Modal } from '../common/Modal'
import { AuthPanel } from './AuthPanel'

export function AuthDialog({ mode, onModeChange, onClose }) {
  return (
    <Modal open={mode !== null} title={AUTH_TITLES[mode]} onClose={onClose}>
      {mode && <AuthPanel mode={mode} onModeChange={onModeChange} onAuthenticated={onClose} />}
    </Modal>
  )
}
