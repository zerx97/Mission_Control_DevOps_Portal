(function(){
    const canvas = document.getElementById('starfield');
    if(!canvas) return;
    const ctx = canvas.getContext('2d');
    let w, h, stars;

    function resize(){
        w = canvas.width = window.innerWidth;
        h = canvas.height = window.innerHeight;
    }

    function makeStars(count){
        const arr = [];
        for(let i=0;i<count;i++){
            arr.push({
                x: Math.random()*w,
                y: Math.random()*h,
                r: Math.random()*1.3 + 0.2,
                s: Math.random()*0.015 + 0.003,
                phase: Math.random()*Math.PI*2
            });
        }
        return arr;
    }

    function draw(t){
        ctx.clearRect(0,0,w,h);
        ctx.fillStyle = '#eaf6ff';
        for(const star of stars){
            const twinkle = 0.5 + 0.5*Math.sin(t*star.s + star.phase);
            ctx.globalAlpha = 0.25 + twinkle*0.6;
            ctx.beginPath();
            ctx.arc(star.x, star.y, star.r, 0, Math.PI*2);
            ctx.fill();
        }
        ctx.globalAlpha = 1;
        requestAnimationFrame(draw);
    }

    window.addEventListener('resize', () => { resize(); stars = makeStars(140); });
    resize();
    stars = makeStars(140);
    requestAnimationFrame(draw);
})();
