import { useState, useEffect } from 'react';
import { Send, Loader2, MessageSquare, Settings, GitCompare, TrendingUp, Clock, FileText } from 'lucide-react';
import { queryApi, ComparisonResult, documentApi, DocumentMetadata } from '../services/api';
import QueryResultDisplay from './QueryResultDisplay';

export default function ComparisonView() {
  const [question, setQuestion] = useState('');
  const [topK, setTopK] = useState(5);
  const [selectedDocumentId, setSelectedDocumentId] = useState<string>('');
  const [documents, setDocuments] = useState<DocumentMetadata[]>([]);
  const [loadingDocuments, setLoadingDocuments] = useState(true);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<ComparisonResult | null>(null);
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
      const comparisonResult = await queryApi.compare(question, topK, documentId);
      setResult(comparisonResult);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to compare frameworks');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-lg shadow-md p-6">
        <div className="flex items-center gap-2 mb-4">
          <GitCompare className="w-5 h-5 text-primary-600" />
          <h2 className="text-xl font-semibold text-gray-800">Compare Frameworks</h2>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <textarea
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              placeholder="Enter your question to compare Spring AI vs LangChain4j..."
              className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent resize-none"
              rows={4}
              disabled={loading}
            />
          </div>

          <div className="flex flex-wrap items-center gap-4">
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
              <Settings className="w-4 h-4 text-gray-500" />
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
                  Comparing...
                </>
              ) : (
                <>
                  <GitCompare className="w-4 h-4" />
                  Compare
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

      {result && (
        <div className="space-y-6">
          {/* Metrics Comparison */}
          <div className="bg-white rounded-lg shadow-md p-6">
            <h3 className="text-lg font-semibold text-gray-800 mb-4">Comparison Metrics</h3>
            <div className="grid grid-cols-2 gap-4">
              <MetricCard
                label="Confidence Score"
                springValue={result.metrics.averageConfidenceSpring}
                langChainValue={result.metrics.averageConfidenceLangChain}
                format={(v) => `${(v * 100).toFixed(1)}%`}
              />
              <MetricCard
                label="Processing Time"
                springValue={result.metrics.processingTimeSpring}
                langChainValue={result.metrics.processingTimeLangChain}
                format={(v) => `${v}ms`}
              />
              <MetricCard
                label="Retrieved Chunks"
                springValue={result.metrics.chunksRetrievedSpring}
                langChainValue={result.metrics.chunksRetrievedLangChain}
                format={(v) => `${v}`}
              />
              <MetricCard
                label="Answer Length"
                springValue={result.metrics.answerLengthSpring}
                langChainValue={result.metrics.answerLengthLangChain}
                format={(v) => `${v} chars`}
              />
            </div>
          </div>

          {/* Side-by-side Results */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div>
              <div className="bg-blue-50 border-l-4 border-blue-500 p-3 mb-4 rounded">
                <h4 className="font-semibold text-blue-800">Spring AI</h4>
              </div>
              <QueryResultDisplay result={result.springAiAnswer} />
            </div>
            <div>
              <div className="bg-green-50 border-l-4 border-green-500 p-3 mb-4 rounded">
                <h4 className="font-semibold text-green-800">LangChain4j</h4>
              </div>
              <QueryResultDisplay result={result.langChain4jAnswer} />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function MetricCard({
  label,
  springValue,
  langChainValue,
  format,
}: {
  label: string;
  springValue: number;
  langChainValue: number;
  format: (v: number) => string;
}) {
  const springBetter = springValue > langChainValue;
  const langChainBetter = langChainValue > springValue;

  return (
    <div className="border border-gray-200 rounded-lg p-4">
      <p className="text-sm font-medium text-gray-700 mb-3">{label}</p>
      <div className="space-y-2">
        <div className="flex items-center justify-between">
          <span className="text-sm text-blue-600">Spring AI:</span>
          <span className={`font-medium ${springBetter ? 'text-blue-700' : 'text-gray-700'}`}>
            {format(springValue)}
            {springBetter && <TrendingUp className="w-4 h-4 inline ml-1" />}
          </span>
        </div>
        <div className="flex items-center justify-between">
          <span className="text-sm text-green-600">LangChain4j:</span>
          <span className={`font-medium ${langChainBetter ? 'text-green-700' : 'text-gray-700'}`}>
            {format(langChainValue)}
            {langChainBetter && <TrendingUp className="w-4 h-4 inline ml-1" />}
          </span>
        </div>
      </div>
    </div>
  );
}

