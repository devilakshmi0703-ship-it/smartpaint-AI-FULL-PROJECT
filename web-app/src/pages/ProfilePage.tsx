import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { User, Loader2, Save } from 'lucide-react';
import { authService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useAuth } from '../store/AuthContext';
import { useToast } from '../store/ToastContext';
import { PageHeader, ErrorBanner, LoadingSpinner } from '../components/ui/Common';

export function ProfilePage() {
  const { user, email, updateUser } = useAuth();
  const { showToast } = useToast();

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const [name, setName] = useState(user?.name || '');
  const [shopName, setShopName] = useState(user?.shop_name || '');
  const [contactNo, setContactNo] = useState(user?.contact_no || '');
  const [gstNo, setGstNo] = useState(user?.gst_no || '');
  const [location, setLocation] = useState(user?.location || '');

  const loadProfile = useCallback(async () => {
    if (!user?.id) {
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await authService.getProfile(user.id);
      if (res.status === 'success' && res.data) {
        setName(res.data.name || '');
        setShopName(res.data.shop_name || '');
        setContactNo(res.data.contact_no || '');
        setGstNo(res.data.gst_no || '');
        setLocation(res.data.location || '');
        updateUser(res.data);
      } else {
        setError(res.message || 'Could not load profile');
      }
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [user?.id, updateUser]);

  useEffect(() => {
    loadProfile();
  }, [loadProfile]);

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!user?.id || !name.trim()) {
      showToast('Owner name is required.', 'error');
      return;
    }

    setSaving(true);
    try {
      const res = await authService.updateProfile({
        user_id: user.id,
        name: name.trim(),
        shop_name: shopName.trim(),
        contact_no: contactNo.trim(),
        gst_no: gstNo.trim(),
        location: location.trim(),
      });
      if (res.status === 'success') {
        updateUser({
          name: name.trim(),
          shop_name: shopName.trim(),
          contact_no: contactNo.trim(),
          gst_no: gstNo.trim(),
          location: location.trim(),
        });
        showToast('Profile updated successfully!', 'success');
      } else {
        showToast(res.message || 'Failed to update profile', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <PageHeader title="Business Profile" subtitle="Manage your shop owner and store information" />
      {error && <ErrorBanner message={error} onRetry={loadProfile} />}

      {loading ? (
        <LoadingSpinner label="Loading profile..." />
      ) : (
        <div className="max-w-2xl card overflow-hidden">
          <div className="bg-brand p-6 text-white flex items-center gap-4">
            <div className="flex h-14 w-14 items-center justify-center rounded-full bg-white/15">
              <User className="h-7 w-7" />
            </div>
            <div>
              <h2 className="text-lg font-bold">{name || 'Shop Owner'}</h2>
              <p className="text-xs text-indigo-200">{email}</p>
            </div>
          </div>

          <form onSubmit={handleSave} className="p-6 space-y-4">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div>
                <label className="label">Owner Name *</label>
                <input type="text" className="input" value={name} onChange={(e) => setName(e.target.value)} required />
              </div>
              <div>
                <label className="label">Shop Name</label>
                <input type="text" className="input" value={shopName} onChange={(e) => setShopName(e.target.value)} />
              </div>
              <div>
                <label className="label">Contact Number</label>
                <input type="tel" className="input" value={contactNo} onChange={(e) => setContactNo(e.target.value)} />
              </div>
              <div>
                <label className="label">GST Number</label>
                <input type="text" className="input" value={gstNo} onChange={(e) => setGstNo(e.target.value)} />
              </div>
            </div>
            <div>
              <label className="label">Location</label>
              <input type="text" className="input" value={location} onChange={(e) => setLocation(e.target.value)} />
            </div>
            <div className="pt-2">
              <button type="submit" disabled={saving} className="btn-primary">
                {saving ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
                Save Changes
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
