"""Tests HTTP réels sur le projet 2; crée une commande de test (2 unités).
Exécution : python tests/test_api.py [http://localhost:8085/UniShop-REST]
Utiliser la base de démonstration dédiée, avec au moins 2 casques en stock.
"""
import json, sys, urllib.request, urllib.error
from decimal import Decimal
BASE = (sys.argv[1] if len(sys.argv)>1 else 'http://localhost:8085/UniShop-REST').rstrip('/')
count = 0

def call(path, code, method='GET', data=None, raw=None, content_type='application/json'):
    global count
    body = raw if raw is not None else (json.dumps(data).encode('utf-8') if data is not None else None)
    req = urllib.request.Request(BASE+path, data=body, method=method, headers={'Accept':'application/json', 'Content-Type':content_type})
    try:
        with urllib.request.urlopen(req,timeout=15) as r:
            status, headers, text = r.status, r.headers, r.read().decode('utf-8')
    except urllib.error.HTTPError as r:
        status, headers, text = r.code, r.headers, r.read().decode('utf-8')
    assert status==code, f'{method} {path}: attendu {code}, reçu {status}: {text[:300]}'
    assert 'application/json' in headers.get('Content-Type',''), f'Pas de JSON : {path}'
    payload=json.loads(text,parse_float=Decimal)
    if code>=400: assert payload['status']==code and payload['message']
    count += 1
    print(f'PASS {method} {path} -> {status}')
    return payload, headers

def main():
    produits,_=call('/api/produits',200); assert len(produits)>=4
    liste,_=call('/api/produits?q=Casque',200); assert len(liste)==1 and liste[0]['id']==4
    liste,_=call('/api/produits?q=Accessoires',200); assert len(liste)==2
    liste,_=call('/api/produits?q=Imprimante',200); assert liste==[]
    avant,_=call('/api/produits/4',200); assert avant['stock']>=2 and Decimal(str(avant['prix']))==Decimal('119.50')
    call('/api/produits/99999999',404); call('/api/produits/abc',400); call('/api/produits/0',400)
    d={'nom':'Client Test REST','email':'test@example.org','produitId':4,'quantite':2}
    call('/api/commandes',400,'POST',dict(d,quantite=0))
    call('/api/commandes',400,'POST',dict(d,email='incorrect'))
    call('/api/commandes',400,'POST',dict(d,nom=''))
    call('/api/commandes',400,'POST',dict(d,quantite=1.5))
    call('/api/commandes',400,'POST',raw=b'{')
    call('/api/commandes',415,'POST',raw=b'hello',content_type='text/plain')
    call('/api/commandes',404,'POST',dict(d,produitId=99999999))
    call('/api/commandes',409,'POST',dict(d,quantite=avant['stock']+1))
    stable,_=call('/api/produits/4',200); assert stable['stock']==avant['stock'], 'Stock modifié après refus'
    cmd,h=call('/api/commandes',201,'POST',d)
    assert cmd['quantite']==2 and cmd['produitId']==4 and Decimal(str(cmd['montantTotal']))==Decimal('239.00') and cmd['statut']=='EN_ATTENTE'
    assert h['Location'].endswith('/api/commandes/'+str(cmd['id']))
    persist,_=call('/api/commandes/'+str(cmd['id']),200); assert persist==cmd
    apres,_=call('/api/produits/4',200); assert apres['stock']==avant['stock']-2
    print(f'SUCCESS: {count} requêtes validées; commande #{cmd["id"]}, stock {avant["stock"]} -> {apres["stock"]}.')

if __name__=='__main__':
    try: main()
    except Exception as e:
        print('FAIL:',e,file=sys.stderr); sys.exit(1)
