import numpy as np
import random

class PSO_SA_Optimizer:
    def __init__(self, food_items, target_calories, max_iter=100):
        self.foods = food_items  # [{'name':str, 'amount':int, 'cal_per_g':float}]
        self.target = target_calories
        self.max_iter = max_iter
        self.n_particles = 10
        self.min_amt = 20   # 최소 그램수
        self.max_amt = 500  # 최대 그램수

    def fitness(self, amounts):
        total_cal = sum(amt * food['cal_per_g'] 
                        for amt, food in zip(amounts, self.foods))
        return abs(self.target - total_cal)

    def optimize(self):
        # 입자 초기화
        particles = np.random.randint(self.min_amt, self.max_amt, 
                                    size=(self.n_particles, len(self.foods)))
        velocity = np.zeros_like(particles)
        pbest = particles.copy()
        pbest_fit = [self.fitness(p) for p in particles]
        gbest = pbest[np.argmin(pbest_fit)]
        gbest_fit = min(pbest_fit)

        # SA 파라미터
        temp = 100.0
        cooling_rate = 0.95

        for _ in range(self.max_iter):
            for i in range(self.n_particles):
                # 속도 업데이트
                r1, r2 = random.random(), random.random()
                velocity[i] = (0.5 * velocity[i] +
                               0.3 * r1 * (pbest[i] - particles[i]) +
                               0.2 * r2 * (gbest - particles[i]))
                
                # 위치 업데이트
                new_position = particles[i] + velocity[i].astype(int)
                new_position = np.clip(new_position, self.min_amt, self.max_amt)
                
                # SA 적용
                new_fit = self.fitness(new_position)
                delta = new_fit - pbest_fit[i]
                
                if delta < 0 or random.random() < np.exp(-delta / temp):
                    particles[i] = new_position
                    pbest_fit[i] = new_fit
                    pbest[i] = new_position
                    
                    if new_fit < gbest_fit:
                        gbest = new_position
                        gbest_fit = new_fit
            
            # 온도 감소
            temp *= cooling_rate
            
        return gbest.tolist()
