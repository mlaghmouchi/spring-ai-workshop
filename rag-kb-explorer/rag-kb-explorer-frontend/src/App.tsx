import { useState } from 'react';
import { FileText, MessageSquare, GitCompare, Upload } from 'lucide-react';
import DocumentUpload from './components/DocumentUpload';
import DocumentList from './components/DocumentList';
import QueryInterface from './components/QueryInterface';
import ComparisonView from './components/ComparisonView';
import { DocumentMetadata } from './services/api';

type Tab = 'upload' | 'documents' | 'query' | 'compare';

function App() {
  const [activeTab, setActiveTab] = useState<Tab>('upload');
  const [documents, setDocuments] = useState<DocumentMetadata[]>([]);

  const handleUploadSuccess = (document: DocumentMetadata) => {
    setDocuments([document, ...documents]);
    setActiveTab('documents');
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow-sm border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <FileText className="w-8 h-8 text-primary-600" />
              <div>
                <h1 className="text-2xl font-bold text-gray-900">RAG Knowledge Base Explorer</h1>
                <p className="text-sm text-gray-500">Compare Spring AI vs LangChain4j</p>
              </div>
            </div>
          </div>
        </div>
      </header>

      {/* Navigation Tabs */}
      <nav className="bg-white border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex space-x-1">
            <TabButton
              icon={<Upload className="w-5 h-5" />}
              label="Upload"
              active={activeTab === 'upload'}
              onClick={() => setActiveTab('upload')}
            />
            <TabButton
              icon={<FileText className="w-5 h-5" />}
              label="Documents"
              active={activeTab === 'documents'}
              onClick={() => setActiveTab('documents')}
            />
            <TabButton
              icon={<MessageSquare className="w-5 h-5" />}
              label="Query"
              active={activeTab === 'query'}
              onClick={() => setActiveTab('query')}
            />
            <TabButton
              icon={<GitCompare className="w-5 h-5" />}
              label="Compare"
              active={activeTab === 'compare'}
              onClick={() => setActiveTab('compare')}
            />
          </div>
        </div>
      </nav>

      {/* Main Content */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {activeTab === 'upload' && <DocumentUpload onUploadSuccess={handleUploadSuccess} />}
        {activeTab === 'documents' && <DocumentList />}
        {activeTab === 'query' && <QueryInterface />}
        {activeTab === 'compare' && <ComparisonView />}
      </main>

      {/* Footer */}
      <footer className="bg-white border-t border-gray-200 mt-12">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <p className="text-center text-sm text-gray-500">
            RAG Knowledge Base Explorer - Spring AI vs LangChain4j Comparison
          </p>
        </div>
      </footer>
    </div>
  );
}

function TabButton({
  icon,
  label,
  active,
  onClick,
}: {
  icon: React.ReactNode;
  label: string;
  active: boolean;
  onClick: () => void;
}) {
  return (
    <button
      onClick={onClick}
      className={`
        flex items-center gap-2 px-4 py-3 text-sm font-medium transition-colors
        ${
          active
            ? 'text-primary-600 border-b-2 border-primary-600 bg-primary-50'
            : 'text-gray-600 hover:text-gray-900 hover:bg-gray-50'
        }
      `}
    >
      {icon}
      {label}
    </button>
  );
}

export default App;

