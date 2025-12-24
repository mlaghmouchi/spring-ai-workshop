# RAG Knowledge Base Explorer - Frontend

A modern React frontend for the RAG Knowledge Base Explorer system that allows you to upload documents, query them using Spring AI or LangChain4j, and compare the results side-by-side.

## Features

- 📄 **Document Management**: Upload PDF, Markdown, and text files
- 🔍 **Query Interface**: Ask questions using either Spring AI or LangChain4j
- ⚖️ **Framework Comparison**: Side-by-side comparison of Spring AI vs LangChain4j results
- 📊 **Metrics Display**: View confidence scores, processing times, and retrieved chunks
- 🎨 **Modern UI**: Beautiful, responsive interface built with React and Tailwind CSS

## Prerequisites

- Node.js 18+ and npm/yarn
- Backend API running on `http://localhost:8080` (or configure via environment variable)

## Installation

```bash
# Install dependencies
npm install

# Or with yarn
yarn install
```

## Configuration

Create a `.env` file in the root directory:

```env
VITE_API_URL=http://localhost:8080/api
```

If not set, the app will use `/api` as the base URL (assuming a proxy setup).

## Development

```bash
# Start development server
npm run dev

# Or with yarn
yarn dev
```

The app will be available at `http://localhost:3000`.

## Build

```bash
# Build for production
npm run build

# Preview production build
npm run preview
```

## Project Structure

```
src/
├── components/          # React components
│   ├── DocumentUpload.tsx
│   ├── DocumentList.tsx
│   ├── QueryInterface.tsx
│   ├── QueryResultDisplay.tsx
│   └── ComparisonView.tsx
├── services/           # API service layer
│   └── api.ts
├── App.tsx            # Main app component
├── main.tsx           # Entry point
└── index.css          # Global styles
```

## Usage

### 1. Upload Documents

- Navigate to the "Upload" tab
- Select a PDF, Markdown, or text file
- Click "Upload Document"
- Wait for processing to complete

### 2. View Documents

- Navigate to the "Documents" tab
- See all uploaded documents with metadata
- Delete documents if needed

### 3. Query Documents

- Navigate to the "Query" tab
- Select framework (Spring AI or LangChain4j)
- Enter your question
- Adjust Top K (number of chunks to retrieve)
- Click "Ask" to get results

### 4. Compare Frameworks

- Navigate to the "Compare" tab
- Enter your question
- Click "Compare" to see side-by-side results
- View comparison metrics (confidence, processing time, etc.)

## API Integration

The frontend communicates with the backend API through the service layer in `src/services/api.ts`. The API endpoints are:

- `POST /documents` - Upload document
- `GET /documents` - List all documents
- `GET /documents/{id}` - Get document by ID
- `DELETE /documents/{id}` - Delete document
- `POST /ask/spring` - Query using Spring AI
- `POST /ask/langchain` - Query using LangChain4j
- `POST /ask/compare` - Compare both frameworks

## Technologies

- **React 18** - UI library
- **TypeScript** - Type safety
- **Vite** - Build tool and dev server
- **Tailwind CSS** - Styling
- **Axios** - HTTP client
- **React Router** - Routing (if needed)
- **Lucide React** - Icons

## Troubleshooting

### API Connection Issues

- Ensure the backend is running on `http://localhost:8080`
- Check CORS settings in the backend
- Verify the API URL in `.env` or `vite.config.ts`

### Build Issues

- Clear `node_modules` and reinstall: `rm -rf node_modules && npm install`
- Check Node.js version: `node --version` (should be 18+)

## License

This project is for educational purposes.

