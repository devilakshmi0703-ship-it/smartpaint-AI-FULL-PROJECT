import { useState, type FormEvent } from 'react';
import { Send, Loader2 } from 'lucide-react';
import { feedbackService } from '../services/endpoints';
import { getErrorMessage } from '../services/api';
import { useAuth } from '../store/AuthContext';
import { useToast } from '../store/ToastContext';
import { PageHeader } from '../components/ui/Common';

const FAQS = [
  {
    q: 'How do I use the AI Wall Visualizer?',
    a: 'Open AI Wall Visualizer, upload a photo of your room, and click directly on a wall to segment and preview paint colors while keeping shadows and furniture intact.',
  },
  {
    q: 'How does the AI Color Predictor work?',
    a: 'Select your room type, lighting, and base color. It fetches room suggestions from the PHP backend and computes HSV color-harmony pairs matched against your live inventory.',
  },
  {
    q: 'Where can I view sales history and export reports?',
    a: 'Open Order History for a searchable list of bills, or Sales Analytics for date-filtered charts, net profit, CSV export, and printable PDF reports.',
  },
];

export function HelpPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const [message, setMessage] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!message.trim()) {
      showToast('Please enter your issue or feedback.', 'error');
      return;
    }
    setSubmitting(true);
    try {
      const res = await feedbackService.submit(user?.id ?? null, message.trim());
      if (res.status === 'success') {
        showToast(res.message || 'Feedback submitted!', 'success');
        setMessage('');
      } else {
        showToast(res.message || 'Failed to submit feedback', 'error');
      }
    } catch (err) {
      showToast(getErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <PageHeader title="Help & Support" subtitle="Frequently asked questions and support feedback" />

      <div className="max-w-2xl space-y-6">
        <div className="card divide-y divide-surface-strokeLight dark:divide-surface-strokeDark">
          {FAQS.map((f) => (
            <div key={f.q} className="p-5">
              <h3 className="text-sm font-semibold text-brand dark:text-indigo-300">{f.q}</h3>
              <p className="mt-1.5 text-sm text-slate-600 dark:text-slate-300">{f.a}</p>
            </div>
          ))}
        </div>

        <form onSubmit={handleSubmit} className="card p-5 space-y-4">
          <h2 className="text-base font-semibold text-slate-900 dark:text-white">Contact Support</h2>
          <div>
            <label className="label">Your Issue or Feedback</label>
            <textarea
              rows={4}
              className="input"
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="Describe your question or issue..."
              required
            />
          </div>
          <button type="submit" disabled={submitting} className="btn-primary">
            {submitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <Send className="h-4 w-4" />}
            Submit Feedback
          </button>
          <p className="text-xs text-slate-400">Or reach us at support@smartpaintai.com</p>
        </form>
      </div>
    </div>
  );
}
