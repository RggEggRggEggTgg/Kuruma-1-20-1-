"""Generate an original seven-car Kuruma 1.21.1 resource/data pack JAR."""
import json, math, struct, zlib, zipfile, pathlib
NS="kuruma_seven"
# name, length, width, roof height, wheelbase, mass, power rpm, torque, redline, color
CARS=[
("falcon_coupe",4.45,1.85,1.28,2.65,1320,6500,310,7600,(35,90,185)),
("summit_suv",4.85,1.95,1.85,2.90,2100,4200,460,5200,(70,110,75)),
("comet_hatch",3.95,1.72,1.48,2.45,1080,5800,190,6800,(230,145,32)),
("vortex_super",4.55,2.02,1.13,2.70,1450,7600,530,8800,(190,35,42)),
("atlas_pickup",5.35,2.02,1.78,3.25,2250,4400,520,5500,(105,105,115)),
("aurora_sedan",4.75,1.85,1.46,2.85,1550,6200,340,7200,(165,170,185)),
("dune_rally",4.15,1.82,1.53,2.52,1240,6400,290,7600,(230,205,55))]
def png(colors):
    # Each swatch occupies a 16-pixel-wide column. OBJ UVs sample its center.
    w,h=16*len(colors),16
    raw=b''.join(b'\x00'+b''.join(bytes(colors[x//16]) for x in range(w)) for y in range(h))
    def chunk(t,d): return struct.pack('!I',len(d))+t+d+struct.pack('!I',zlib.crc32(t+d)&0xffffffff)
    return b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('!2I5B',w,h,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(raw))+chunk(b'IEND',b'')
def mesh(car,idx):
    name,L,W,H,wb,mass,rpm,torque,red,color=car
    colors=[color,(28,34,42),(110,160,185),(225,225,210),(170,30,25),(70,75,80)]
    out=['# Original procedural body; front is -Z', 'o body']
    for i in range(len(colors)): out.append('vt %.6f 0.5'%((i+.5)/len(colors)))
    n=0
    def poly(points,mat):
        nonlocal n
        for x,y,z in points: out.append('v %.5f %.5f %.5f'%(x,y,z))
        out.append('f '+' '.join(str(n+i+1)+'/'+str(mat+1) for i in range(len(points))))
        n+=len(points)
    def box(x0,y0,z0,x1,y1,z1,m):
        a=(x0,y0,z0); b=(x1,y0,z0); c=(x1,y1,z0); d=(x0,y1,z0)
        e=(x0,y0,z1); f=(x1,y0,z1); g=(x1,y1,z1); h=(x0,y1,z1)
        for p in [(a,d,c,b),(e,f,g,h),(a,e,h,d),(b,c,g,f),(d,h,g,c),(a,b,f,e)]: poly(p,m)
    def shell(z0,z1,y0,y1,w0,w1,m):
        a=(-w0,y0,z0); b=(w0,y0,z0); c=(w1,y1,z1); d=(-w1,y1,z1)
        # sloping top between two cross-sections
        poly([a,b,c,d],m)
    # body lower sill and upper deck, wheel arches cut out between separate sections
    r=.36 if name in ('falcon_coupe','vortex_super','aurora_sedan') else .40
    base=.32 if name in ('falcon_coupe','vortex_super') else .42
    if name=='summit_suv' or name=='atlas_pickup': base=.52; r=.46
    half=W/2; front=-L/2; rear=L/2; axle=wb/2
    # low central chassis and body panels
    box(-half*.86,base,front,half*.86,base+.19,rear,0)
    box(-half,base+.17,front,half,base+.36,rear,0)
    box(-half*.95,base+.35,front,half*.95,base+.46,rear,0)
    # cabin with slanted windshield and rear glass
    roof=H; belt=base+.46
    cabfront=front+L*(.32 if idx in (1,4) else .37)
    cabrear=rear-L*(.28 if idx in (0,3) else .15)
    if idx==4: cabrear=front+L*.61
    topfront=cabfront+L*.10; toprear=cabrear-L*.07
    w=half*.82; tw=half*.70
    poly([(-w,belt,cabfront),(w,belt,cabfront),(tw,roof,topfront),(-tw,roof,topfront)],2)
    poly([(-tw,roof,toprear),(tw,roof,toprear),(w,belt,cabrear),(-w,belt,cabrear)],2)
    poly([(-tw,roof,topfront),(tw,roof,topfront),(tw,roof,toprear),(-tw,roof,toprear)],0)
    for s in (-1,1):
        poly([(s*w,belt,cabfront),(s*tw,roof,topfront),(s*tw,roof,toprear),(s*w,belt,cabrear)],2)
        box(s*w-.035,belt,cabfront,s*w+.035,roof, cabfront+.09,0)
        mid=(cabfront+cabrear)/2
        box(s*w-.03,belt,mid,s*w+.03,roof,mid+.08,0)
        box(s*half-.025,base+.27,front+.12,s*half+.025,base+.31,rear-.12,5)
    # lights, grille, bumpers
    box(-half*.88,base+.20,front-.035,half*.88,base+.30,front+.02,5)
    box(-half*.42,base+.31,front-.04,half*.42,base+.43,front,1)
    for s in (-1,1):
        x=s*half*.68
        box(x-half*.20,base+.34,front-.045,x+half*.20,base+.43,front,3)
        box(x-half*.20,base+.32,rear,x+half*.20,base+.43,rear+.04,4)
    if idx in (0,3,6):
        box(-half*.85,belt+.07,rear-.17,half*.85,belt+.12,rear+.12,0)
    if idx==4:
        box(-half,base+.44,cabrear, -half+.10,base+.75,rear,0)
        box(half-.10,base+.44,cabrear,half,base+.75,rear,0)
    return '\n'.join(out)+'\n',png(colors),r
def main():
    files={}
    def put(path,obj): files[path]=json.dumps(obj,indent=2).encode()
    put('fabric.mod.json',{'schemaVersion':1,'id':NS,'version':'1.0.0','name':'Kuruma Seven Vehicle Pack','description':'Seven original vehicle presets and procedural body models.','license':'CC0-1.0','environment':'*','depends':{'minecraft':'~1.21.1','kurumamod':'*'}})
    lang={}
    for i,c in enumerate(CARS):
        name,L,W,H,wb,mass,rpm,torque,red,color=c
        model,tex,r=mesh(c,i)
        files[f'assets/{NS}/models/entity/{name}.obj']=model.encode()
        files[f'assets/{NS}/textures/entity/{name}.png']=tex
        values={'wheel_base':wb,'track_width':W-.18,'wheel_radius':r,'mass':mass,'weight_distribution':0.54,'drive_layout':(1,2,0,1,2,1,2)[i],'stroke':0.48 if i in (1,4,6) else 0.32,'static_sag':0.60,'body_clearance':0.35 if i in (1,4,6) else 0.20,'front_bump_damping':1.0,'front_rebound_damping':1.0,'rear_bump_damping':1.0,'rear_rebound_damping':1.0,'front_anti_roll':5000 if i in (1,4) else 6500,'rear_anti_roll':3500 if i in (1,4) else 5500,'peak_power_rpm':rpm,'peak_torque':torque,'peak_torque_rpm':int(rpm*.68),'redline_rpm':red,'drag_area':W*H*.35,'rolling_resistance':.16 if i in (1,4,6) else .12,'max_steer':0.5585}
        put(f'data/{NS}/cars/{name}.json',{'order':100+i,'values':values})
        put(f'assets/{NS}/vehicles/{name}.json',{'body':{'model':f'{NS}:models/entity/{name}.obj','texture':f'{NS}:textures/entity/{name}.png'},'designRideHeight':r+.15,'seat':[.4,-.4,0.1],'shadowRadius':L*.35,'sounds':{'engine':{'type':('diesel4','diesel4','i4_turbo','flat6','diesel4','i6','i4_turbo')[i],'pitch':1.0,'load':1.0}}})
        lang[f'car.{NS}.{name}']=name.replace('_',' ').title()
    put(f'assets/{NS}/lang/en_us.json',lang)
    pathlib.Path('dist').mkdir(exist_ok=True)
    with zipfile.ZipFile('dist/kuruma-seven-1.21.1.jar','w',zipfile.ZIP_DEFLATED) as z:
        for p,b in files.items(): z.writestr(p,b)
    print('Generated',len(CARS),'vehicles;',len(files),'files')
if __name__=='__main__': main()
