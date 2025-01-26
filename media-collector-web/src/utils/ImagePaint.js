function generateHandle(amount, isStop, shuffle = true) {
    let list = []
    let running = 0
    let stop = true;
    let render = () => {

        console.debug("render ", running);
        while (true) {
            if (stop) {
                return;
            }
            if (running >= amount) {
                console.debug("wait for render,now render is ", running);
                regNextRender();
                return;
            }
            let tasks = list.shift();
            if (shuffle) {
                //打乱前十个顺序·
                list.shuffle(10);
            }
            if (tasks) {
                running++;
                tasks()
                    .catch(error => {
                        console.debug(error);
                    })
                    .finally(() => {
                        running--;
                    });
            } else {
                stop = true;
                return;
            }

        }

    }
    let regNextRender = () => {
        if (isStop && isStop()) {
            return;
        }
        // setTimeout(render, 50);
        setTimeout(render, 0);
    };

    return (fun) => {
        if (isStop && isStop()) {
            stop = true;
            return;
        }
        list.push(fun)
        if (stop) {
            stop = false;
            regNextRender();
        }

    };
}

export default generateHandle
