import http from 'node:http';
const port = Number(process.env.PORT || 3000);
const capabilities = ['chat','image','video','audio','templates'].map(id=>({id,status:'not_configured'}));
const server = http.createServer((req,res)=>{
  res.setHeader('Content-Type','application/json; charset=utf-8');
  res.setHeader('Cache-Control','no-store');
  const path = new URL(req.url,'http://localhost').pathname;
  if(req.method==='GET' && path==='/health') return res.end(JSON.stringify({status:'ok',service:'zeus-ai'}));
  if(req.method==='GET' && path==='/api/capabilities') return res.end(JSON.stringify({capabilities}));
  res.statusCode=404; res.end(JSON.stringify({error:'not_found'}));
});
server.listen(port,'0.0.0.0');
