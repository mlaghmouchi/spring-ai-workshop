import { useState, useEffect } from 'react';
import { Send, Loader2, MessageSquare, Settings, FileText } from 'lucide-react';
import { queryApi, QueryResult, documentApi, DocumentMetadata } from '../services/api';
import QueryResultDisplay from './QueryResultDisplay';

interface QueryInterfaceProps {
  onQueryComplete?: (result: QueryResult) => void;
}

export default function QueryInterface({ onQueryComplete }: QueryInterfaceProps) {
  const [question, setQuestion] = useState('');
  const [framework, setFramework] = useState<'spring' | 'langchain'>('spring');
  const [topK, setTopK] = useState(5);
  const [selectedDocumentId, setSelectedDocumentId] = useState<string>('');
  const [documents, setDocuments] = useState<DocumentMetadata[]>([]);
  const [loadingDocuments, setLoadingDocuments] = useState(true);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<QueryResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchDocuments = async () => {
      try {
        const docs = await documentApi.getAll();
        setDocuments(docs);
      } catch (error) {
        console.error('Failed to fetch documents:', error);
      } finally {
        setLoadingDocuments(false);
      }
    };
    fetchDocuments();
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!question.trim()) return;

    setLoading(true);
    setError(null);
    setResult(null);

    try {
      const documentId = selectedDocumentId || undefined;
      const queryResult = await queryApi.ask(question, framework, topK, documentId);
      setResult(queryResult);
      onQueryComplete?.(queryResult);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to process query');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-lg shadow-md p-6">
        <div className="flex items-center gap-2 mb-4">
          <MessageSquare className="w-5 h-5 text-primary-600" />
          <h2 className="text-xl font-semibold text-gray-800">Ask a Question</h2>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <textarea
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              placeholder="Enter your question about the documents..."
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent resize-none"
              rows={4}
              disabled={loading}
            />
          </div>

          <div className="flex flex-wrap items-center gap-4">
            <div className="flex items-center gap-2">
              <Settings className="w-4 h-4 text-gray-500" />
              <label className="text-sm font-medium text-gray-700">Framework:</label>
              <select
                value={framework}
                onChange={(e) => setFramework(e.target.value as 'spring' | 'langchain')}
                className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                disabled={loading}
              >
                <option value="spring">Spring AI</option>
                <option value="langchain">LangChain4j</option>
              </select>
            </div>

            <div className="flex items-center gap-2">
              <FileText className="w-4 h-4 text-gray-500" />
              <label className="text-sm font-medium text-gray-700">Document:</label>
              <select
                value={selectedDocumentId}
                onChange={(e) => setSelectedDocumentId(e.target.value)}
                className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent min-w-[200px]"
                disabled={loading || loadingDocuments}
              >
                <option value="">All Documents</option>
                {documents
                  .filter(doc => doc.processingStatus === 'COMPLETED')
                  .map((doc) => (
                    <option key={doc.id} value={doc.id}>
                      {doc.fileName}
                    </option>
                  ))}
              </select>
            </div>

            <div className="flex items-center gap-2">
              <label className="text-sm font-medium text-gray-700">Top K:</label>
              <input
                type="number"
                min="1"
                max="20"
                value={topK}
                onChange={(e) => setTopK(parseInt(e.target.value) || 5)}
                className="w-20 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                disabled={loading}
              />
            </div>

            <button
              type="submit"
              disabled={!question.trim() || loading}
              className="ml-auto bg-primary-600 text-white px-6 py-2 rounded-lg font-medium hover:bg-primary-700 disabled:bg-gray-300 disabled:cursor-not-allowed transition-colors flex items-center gap-2"
            >
              {loading ? (
                <>
                  <Loader2 className="w-4 h-4 animate-spin" />
                  Processing...
                </>
              ) : (
                <>
                  <Send className="w-4 h-4" />
                  Ask
                </>
              )}
            </button>
          </div>
        </form>

        {error && (
          <div className="mt-4 bg-red-50 border border-red-200 rounded-lg p-3">
            <p className="text-sm text-red-600">{error}</p>
          </div>
        )}
      </div>

      {result && <QueryResultDisplay result={result} />}
    </div>
  );
}

