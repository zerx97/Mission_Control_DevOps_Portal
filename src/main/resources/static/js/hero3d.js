(function(){
    const mount = document.getElementById('hero-canvas');
    if(!mount || typeof THREE === 'undefined') return;

    const width = mount.clientWidth || window.innerWidth;
    const height = mount.clientHeight || 640;

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(50, width/height, 0.1, 1000);
    camera.position.z = 6;

    const renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true });
    renderer.setSize(width, height);
    renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
    mount.appendChild(renderer.domElement);

    // Wireframe globe
    const globeGeo = new THREE.IcosahedronGeometry(2.1, 3);
    const globeMat = new THREE.MeshBasicMaterial({ color: 0x3fd9ff, wireframe: true, transparent: true, opacity: 0.35 });
    const globe = new THREE.Mesh(globeGeo, globeMat);
    scene.add(globe);

    // Inner glow core
    const coreGeo = new THREE.IcosahedronGeometry(1.5, 1);
    const coreMat = new THREE.MeshBasicMaterial({ color: 0xff8a3d, wireframe: true, transparent: true, opacity: 0.18 });
    const core = new THREE.Mesh(coreGeo, coreMat);
    scene.add(core);

    // Orbiting ring (satellite path)
    const ringGeo = new THREE.TorusGeometry(3, 0.008, 8, 100);
    const ringMat = new THREE.MeshBasicMaterial({ color: 0x8b9bbd, transparent: true, opacity: 0.4 });
    const ring = new THREE.Mesh(ringGeo, ringMat);
    ring.rotation.x = Math.PI / 2.6;
    scene.add(ring);

    // Satellite dot on the ring
    const satGeo = new THREE.SphereGeometry(0.05, 8, 8);
    const satMat = new THREE.MeshBasicMaterial({ color: 0xff8a3d });
    const satellite = new THREE.Mesh(satGeo, satMat);
    scene.add(satellite);

    // Star particles
    const starGeo = new THREE.BufferGeometry();
    const starCount = 400;
    const positions = new Float32Array(starCount * 3);
    for(let i=0;i<starCount;i++){
        positions[i*3] = (Math.random()-0.5) * 30;
        positions[i*3+1] = (Math.random()-0.5) * 20;
        positions[i*3+2] = (Math.random()-0.5) * 20 - 5;
    }
    starGeo.setAttribute('position', new THREE.BufferAttribute(positions, 3));
    const starMat = new THREE.PointsMaterial({ color: 0xffffff, size: 0.03, transparent: true, opacity: 0.7 });
    const stars = new THREE.Points(starGeo, starMat);
    scene.add(stars);

    let mouseX = 0;
    document.addEventListener('mousemove', (e) => {
        mouseX = (e.clientX / window.innerWidth - 0.5) * 0.6;
    });

    let angle = 0;
    function animate(){
        angle += 0.006;
        globe.rotation.y += 0.0018;
        core.rotation.y -= 0.0012;
        stars.rotation.y += 0.0002;

        satellite.position.set(Math.cos(angle)*3, 0, Math.sin(angle)*3);
        satellite.position.applyAxisAngle(new THREE.Vector3(1,0,0), Math.PI/2.6);

        scene.rotation.y += (mouseX - scene.rotation.y) * 0.02;

        renderer.render(scene, camera);
        requestAnimationFrame(animate);
    }
    animate();

    window.addEventListener('resize', () => {
        const w = mount.clientWidth || window.innerWidth;
        const h = mount.clientHeight || 640;
        camera.aspect = w/h;
        camera.updateProjectionMatrix();
        renderer.setSize(w, h);
    });
})();
