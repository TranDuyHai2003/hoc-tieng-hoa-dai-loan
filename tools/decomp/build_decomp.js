var fs=require('fs');
function rows(f){return fs.readFileSync(f,'utf8').trim().split('\n').map(l=>l.split('|'));}
var R={};rows(__dirname+'/radicals.txt').forEach(a=>{R[a[0]]=[a[1],a[2],a[3]||''];});
var C={};rows(__dirname+'/components.txt').forEach(a=>{C[a[0]]=[a[1],a[2],a[3]||''];});
var D={};(['c1','c2','c3'].map(f=>fs.readFileSync(__dirname+'/'+f+'.txt','utf8').trim()).join('\n')).trim().split('\n').forEach(l=>{var m=l.match(/^(.)=([^:]*):([^:]*):(.*)$/);D[m[1]]=[m[2],m[3],m[4]];});
var out='/* Phân tích mặt chữ: bộ thủ, thành phần, gợi ý nhớ. Sinh bởi tools/build_decomp (dữ liệu viết tay). */\n';
out+='window.RADICALS = '+JSON.stringify(R)+';\n';
out+='window.COMPONENTS = '+JSON.stringify(C)+';\n';
out+='window.CHARDECOMP = '+JSON.stringify(D)+';\n';
fs.writeFileSync(process.argv[2],out);
console.log('radicals',Object.keys(R).length,'components',Object.keys(C).length,'chars',Object.keys(D).length,'bytes',out.length);
